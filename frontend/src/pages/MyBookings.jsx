import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { errorMessage, getMyBookings } from '../api/services'
import { fmtDate, fmtTime, rupees } from '../utils/format'
import Alert from '../components/Alert'
import Loading from '../components/Loading'

const BADGE = {
  CONFIRMED: 'bg-ok/15 text-ok',
  PENDING: 'bg-brass-400/15 text-brass-300',
  EXPIRED: 'bg-velvet-700 text-mute',
  CANCELLED: 'bg-velvet-700 text-mute',
}
const BADGE_TEXT = { CONFIRMED: 'Confirmed', PENDING: 'Awaiting payment', EXPIRED: 'Expired', CANCELLED: 'Cancelled' }

export default function MyBookings() {
  const [bookings, setBookings] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    getMyBookings()
      .then(setBookings)
      .catch((e) => setError(errorMessage(e)))
  }, [])

  return (
    <div>
      <h1 className="font-display text-4xl font-bold">My bookings</h1>
      <div className="mt-6 space-y-4">
        <Alert>{error}</Alert>
        {!bookings && !error && <Loading />}
        {bookings && bookings.length === 0 && (
          <p className="py-6 text-mute">
            You haven’t booked anything yet. <Link to="/" className="text-brass-300 underline">Find a movie</Link>
          </p>
        )}
        {(bookings || []).map((b) => (
          <article key={b.bookingRef} className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-velvet-700 bg-velvet-900 p-5">
            <div>
              <h2 className="font-display text-xl font-semibold">{b.movieTitle}</h2>
              <p className="text-sm text-mute">
                {b.theaterName}, {fmtDate(b.showTime)} at {fmtTime(b.showTime)}
              </p>
              <p className="mt-1 text-sm">
                {b.seats?.length ? `Seats ${b.seats.join(', ')}` : 'Seats released'}, {rupees(b.totalAmount)}
              </p>
            </div>
            <div className="flex items-center gap-3">
              <span className={`rounded-full px-3 py-1 text-sm ${BADGE[b.status]}`}>{BADGE_TEXT[b.status]}</span>
              {(b.status === 'CONFIRMED' || b.status === 'PENDING') && (
                <Link to={`/checkout/${b.bookingRef}`} className="btn-outline px-4 py-1.5 text-sm">
                  {b.status === 'CONFIRMED' ? 'View ticket' : 'Pay now'}
                </Link>
              )}
            </div>
          </article>
        ))}
      </div>
    </div>
  )
}
