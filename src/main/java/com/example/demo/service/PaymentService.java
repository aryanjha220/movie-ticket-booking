package com.example.demo.service;

import com.example.demo.dto.BookingResponse;
import com.example.demo.dto.OrderResponse;
import com.example.demo.dto.VerifyPaymentRequest;
import com.example.demo.entity.Booking;
import com.example.demo.entity.BookingStatus;
import com.example.demo.entity.Payment;
import com.example.demo.entity.PaymentStatus;
import com.example.demo.exception.BookingExpiredException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Razorpay payments. If no Razorpay keys are configured the service runs in MOCK mode
 * (fake order, no real money), so the whole flow can be demonstrated without an account.
 *
 * Money rule: the amount always comes from OUR database, never from the browser.
 */
@Service
public class PaymentService {
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final String MOCK_PREFIX = "order_mock_";

    private final BookingRepository bookingRepo;
    private final PaymentRepository paymentRepo;
    private final BookingService bookingService;
    private final EmailService emailService;
    private final TransactionTemplate tx;
    private final RestClient razorpay;
    private final String keyId;
    private final String keySecret;

    public PaymentService(BookingRepository bookingRepo, PaymentRepository paymentRepo,
                          BookingService bookingService, EmailService emailService, TransactionTemplate tx,
                          @Value("${razorpay.key-id}") String keyId,
                          @Value("${razorpay.key-secret}") String keySecret) {
        this.bookingRepo = bookingRepo;
        this.paymentRepo = paymentRepo;
        this.bookingService = bookingService;
        this.emailService = emailService;
        this.tx = tx;
        this.keyId = keyId == null ? "" : keyId;
        this.keySecret = keySecret == null ? "" : keySecret;
        this.razorpay = RestClient.builder()
                .baseUrl("https://api.razorpay.com/v1")
                .defaultHeaders(h -> h.setBasicAuth(this.keyId, this.keySecret))
                .build();
    }

    private boolean mock() { return keyId.isBlank(); }

    private record Prepared(Integer bookingId, BigDecimal amount, long paise, String existingOrderId) {}

    // ───────────── 1. CREATE ORDER ─────────────
    public OrderResponse createOrder(String email, String bookingRef) {
        if (!mock() && keySecret.isBlank())
            throw new IllegalArgumentException("Payments are not set up on this server yet");

        // Step A (DB): validate the booking and work out the amount
        Prepared p = tx.execute(status -> {
            Booking b = bookingRepo.findByBookingRef(bookingRef)
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
            if (!b.getUser().getEmail().equals(email)) throw new AccessDeniedException("Not your booking");
            if (b.getStatus() != BookingStatus.PENDING || b.getExpiresAt().isBefore(LocalDateTime.now()))
                throw new BookingExpiredException("This booking has expired");

            long paise = b.getTotalAmount().movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
            Payment existing = paymentRepo.findByBookingId(b.getId()).orElse(null);
            if (existing != null && (existing.getStatus() == PaymentStatus.SUCCESS
                    || existing.getStatus() == PaymentStatus.REFUNDED))
                throw new IllegalArgumentException("This booking has already been paid");
            // double-click safe: reuse the order we already created
            if (existing != null && existing.getStatus() == PaymentStatus.CREATED)
                return new Prepared(b.getId(), b.getTotalAmount(), paise, existing.getProviderOrderId());
            return new Prepared(b.getId(), b.getTotalAmount(), paise, null);
        });

        if (p.existingOrderId() != null)
            return new OrderResponse(p.existingOrderId(), p.paise(), "INR", mock() ? "mock" : keyId);

        // Step B (network, outside any DB transaction): create the order at Razorpay
        String orderId;
        if (mock()) {
            orderId = MOCK_PREFIX + UUID.randomUUID();
        } else {
            try {
                Map<?, ?> res = razorpay.post().uri("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("amount", p.paise(), "currency", "INR", "receipt", bookingRef))
                        .retrieve().body(Map.class);
                orderId = String.valueOf(res.get("id"));
            } catch (RestClientException e) {
                log.error("Razorpay order creation failed", e);
                throw new IllegalArgumentException("Couldn’t reach the payment provider. Please try again.");
            }
        }

        // Step C (DB): remember the order
        final String savedOrderId = orderId;
        tx.executeWithoutResult(status -> {
            Payment pay = paymentRepo.findByBookingId(p.bookingId()).orElseGet(Payment::new);
            pay.setBooking(bookingRepo.getReferenceById(p.bookingId()));
            pay.setProvider(mock() ? "MOCK" : "RAZORPAY");
            pay.setProviderOrderId(savedOrderId);
            pay.setProviderPaymentId(null);
            pay.setAmount(p.amount());
            pay.setStatus(PaymentStatus.CREATED);
            paymentRepo.save(pay);
        });
        return new OrderResponse(orderId, p.paise(), "INR", mock() ? "mock" : keyId);
    }

    // ───────────── 2. VERIFY + CONFIRM ─────────────
    public BookingResponse verify(String email, VerifyPaymentRequest r) {
        // 1. Is this proof really from Razorpay? (HMAC signature, forged calls fail here)
        if (mock()) {
            if (!"mock".equals(r.razorpaySignature()) || !r.razorpayOrderId().startsWith(MOCK_PREFIX))
                throw new IllegalArgumentException("Payment verification failed");
        } else if (!validSignature(r.razorpayOrderId(), r.razorpayPaymentId(), r.razorpaySignature())) {
            throw new IllegalArgumentException("Payment verification failed");
        }

        // 2. Record that the money was received (committed on its own, so it survives later problems)
        Boolean alreadyDone = tx.execute(status -> {
            Payment p = paymentRepo.findByProviderOrderId(r.razorpayOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Payment order not found"));
            Booking b = p.getBooking();
            if (!b.getBookingRef().equals(r.bookingRef()) || !b.getUser().getEmail().equals(email))
                throw new AccessDeniedException("Not your booking");
            if (p.getStatus() == PaymentStatus.REFUNDED)
                throw new BookingExpiredException("This payment was refunded because the seat hold expired");
            if (p.getStatus() == PaymentStatus.SUCCESS) return true;   // a retry of the same call
            p.setProviderPaymentId(r.razorpayPaymentId());
            p.setStatus(PaymentStatus.SUCCESS);
            return false;
        });

        // 3. Confirm the seats. If the 10-minute hold already ran out, give the money back.
        try {
            BookingResponse confirmed = bookingService.confirmBooking(r.bookingRef());
            if (!Boolean.TRUE.equals(alreadyDone))
                CompletableFuture.runAsync(() -> emailService.sendTicket(email, confirmed));
            return confirmed;
        } catch (BookingExpiredException late) {
            refund(r.razorpayPaymentId(), r.razorpayOrderId());
            throw late;
        }
    }

    private void refund(String paymentId, String orderId) {
        try {
            if (!mock()) {
                razorpay.post().uri("/payments/{id}/refund", paymentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("speed", "normal"))
                        .retrieve().toBodilessEntity();
            }
            tx.executeWithoutResult(status ->
                    paymentRepo.findByProviderOrderId(orderId).ifPresent(p -> p.setStatus(PaymentStatus.REFUNDED)));
            log.info("Refunded late payment {}", paymentId);
        } catch (RuntimeException e) {
            log.error("REFUND FAILED for payment {}. Refund it manually in the Razorpay dashboard.", paymentId, e);
        }
    }

    private boolean validSignature(String orderId, String paymentId, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal((orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8));
            String expected = HexFormat.of().formatHex(digest);
            return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                                         signature.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
