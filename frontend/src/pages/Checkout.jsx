import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { cancelBooking, createOrder, errorMessage, getBooking, verifyPayment } from '../api/services'
import { useAuth } from '../context/AuthContext'
import { loadRazorpay } from '../utils/razorpay'
import { rupees } from '../utils/format'
import HoldCountdown from '../components/HoldCountdown'
import TicketPass from '../components/TicketPass'
import Alert from '../components/Alert'
import Loading from '../components/Loading'

export default function Checkout() {
  const { ref } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()
  const [booking, setBooking] = useState(null)
  const [expired, setExpired] = useState(false)
  const [paying, setPaying] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  const load = useCallback(
    () => getBooking(ref).then(setBooking).catch((e) => setError(errorMessage(e))),
    [ref]
  )
  useEffect(() => {
    load()
  }, [load])

  const cancel = async () => {
    try {
      await cancelBooking(ref)
      navigate('/')
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  // Send the payment proof to our server. The server checks it and confirms the seats.
  const finishPayment = async (resp) => {
    try {
      const confirmed = await verifyPayment({
        bookingRef: ref,
        razorpayOrderId: resp.razorpay_order_id,
        razorpayPaymentId: resp.razorpay_payment_id,
        razorpaySignature: resp.razorpay_signature,
      })
      setBooking(confirmed)
    } catch (e) {
      if (e.response?.status === 410) {
        setNotice('Your payment arrived after the seat hold ended. The amount is being refunded to your original payment method.')
      } else {
        setError(errorMessage(e, 'Your payment went through but we couldn’t confirm the booking. Check My bookings in a minute.'))
      }
      load()
    } finally {
      setPaying(false)
    }
  }

  const pay = async () => {
    setError('')
    setNotice('')
    setPaying(true)
    try {
      const order = await createOrder(ref)

      // Demo mode: the server has no Razorpay keys, so simulate a successful payment
      if (order.keyId === 'mock') {
        const ok = window.confirm('Demo mode: no real payment gateway is connected, and no money is charged. Simulate a successful payment?')
        if (!ok) return setPaying(false)
        return finishPayment({
          razorpay_order_id: order.orderId,
          razorpay_payment_id: `pay_mock_${Date.now()}`,
          razorpay_signature: 'mock',
        })
      }

      await loadRazorpay()
      const rzp = new window.Razorpay({
        key: order.keyId,
        amount: order.amount, // in paise, decided by the server
        currency: order.currency,
        order_id: order.orderId,
        name: 'Marquee',
        description: `${booking.movieTitle}, seats ${booking.seats.join(' ')}`,
        prefill: { name: user?.name },
        theme: { color: '#e3b24f' },
        handler: finishPayment,
        modal: { ondismiss: () => setPaying(false) },
      })
      rzp.on('payment.failed', (r) => {
        setError(r?.error?.description || 'The payment failed. You can try again before the timer runs out.')
        setPaying(false)
      })
      rzp.open()
    } catch (e) {
      setError(errorMessage(e))
      setPaying(false)
    }
  }

  if (!booking) return error ? <Alert>{error}</Alert> : <Loading />

  // ---- Confirmed: show the ticket ----
  if (booking.status === 'CONFIRMED') {
    return (
      <div className="mx-auto max-w-sm">
        <h1 className="font-display text-4xl font-bold">You’re booked</h1>
        <p className="mb-6 mt-2 text-mute">Show this pass at the theater. A copy is emailed if email is set up.</p>
        <Alert type="success">{notice}</Alert>
        <TicketPass booking={booking} />
        <div className="mt-6 text-center">
          <Link to="/my-bookings" className="btn-outline">
            See all bookings
          </Link>
        </div>
      </div>
    )
  }

  // ---- Pending and still inside the 10-minute window: pay ----
  if (booking.status === 'PENDING' && !expired) {
    return (
      <div className="mx-auto max-w-sm">
        <h1 className="font-display text-4xl font-bold">Complete your payment</h1>
        <div className="my-6 text-center">
          <p className="mb-1 text-sm text-mute">Your seats are held for</p>
          <HoldCountdown expiresAt={booking.expiresAt} onExpire={() => setExpired(true)} />
        </div>

        <div className="space-y-3">
          <Alert>{error}</Alert>
          <Alert type="info">{notice}</Alert>
        </div>

        <div className="mt-4">
          <TicketPass booking={booking} />
        </div>

        <button className="btn-primary mt-6 w-full" onClick={pay} disabled={paying}>
          {paying ? 'Waiting for payment…' : `Pay ${rupees(booking.totalAmount)}`}
        </button>
        <button className="btn-ghost mt-2 w-full" onClick={cancel} disabled={paying}>
          Cancel and release seats
        </button>
        <p className="mt-4 text-center text-xs text-mute">
          This is a demo site. Payments run in test mode and no real money is charged.
        </p>
      </div>
    )
  }

  // ---- Expired / cancelled ----
  const label = booking.status === 'CANCELLED' ? 'This booking was cancelled.' : 'Your seat hold ended before payment.'
  return (
    <div className="mx-auto max-w-sm text-center">
      <h1 className="font-display text-4xl font-bold">{label}</h1>
      <div className="mt-4 space-y-3 text-left">
        <Alert type="info">{notice}</Alert>
        <Alert>{error}</Alert>
      </div>
      <p className="mt-3 text-mute">The seats are available again. You can pick them again if no one else has.</p>
      <Link to={`/shows/${booking.showId}/seats`} className="btn-primary mt-6">
        Choose seats again
      </Link>
    </div>
  )
}
