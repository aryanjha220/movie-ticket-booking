import { fmtDate, fmtTime, rupees } from '../utils/format'

// The booking pass: movie on top, a perforation, seats and reference on the stub
export default function TicketPass({ booking }) {
  const seats = booking.seats?.length ? booking.seats.join(', ') : null
  return (
    <article className="relative mx-auto w-full max-w-sm overflow-hidden rounded-3xl bg-velvet-800 ring-1 ring-velvet-700">
      <div className="p-6">
        <h2 className="font-display text-3xl font-bold leading-tight">{booking.movieTitle}</h2>
        <p className="mt-3 text-mute">{booking.theaterName}</p>
        <p className="font-medium">
          {fmtDate(booking.showTime)} at {fmtTime(booking.showTime)}
        </p>
      </div>

      {/* Perforation: two notches cut into the edges plus a dashed line */}
      <div aria-hidden="true" className="relative h-6">
        <span className="absolute -left-3 top-0 h-6 w-6 rounded-full bg-velvet-950" />
        <span className="absolute -right-3 top-0 h-6 w-6 rounded-full bg-velvet-950" />
        <div className="absolute inset-x-5 top-1/2 border-t-2 border-dashed border-velvet-600" />
      </div>

      <div className="p-6 pt-3">
        <p className="text-sm text-mute">Seats</p>
        <p className="font-display text-2xl font-semibold text-brass-300">{seats ?? 'Released'}</p>
        <div className="mt-5 flex items-end justify-between">
          <div>
            <p className="text-sm text-mute">Total</p>
            <p className="font-semibold">{rupees(booking.totalAmount)}</p>
          </div>
          <div className="text-right">
            <p className="text-sm text-mute">Booking ID</p>
            <p className="font-mono text-sm">{booking.bookingRef.slice(0, 8)}</p>
          </div>
        </div>
      </div>
    </article>
  )
}
