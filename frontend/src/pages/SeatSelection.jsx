import { useCallback, useEffect, useState } from 'react'
import { useLocation, useNavigate, useParams } from 'react-router-dom'
import { errorMessage, getSeatMap, holdSeats } from '../api/services'
import { useAuth } from '../context/AuthContext'
import { rupees } from '../utils/format'
import SeatGrid from '../components/SeatGrid'
import Alert from '../components/Alert'
import Loading from '../components/Loading'

const MAX_SEATS = 6

export default function SeatSelection() {
  const { showId } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [seats, setSeats] = useState(null)
  const [selected, setSelected] = useState([])
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const load = useCallback(
    () => getSeatMap(showId).then(setSeats).catch((e) => setError(errorMessage(e))),
    [showId]
  )

  // Refresh every 5 seconds so other people's holds show up without a reload
  useEffect(() => {
    load()
    const id = setInterval(load, 5000)
    return () => clearInterval(id)
  }, [load])

  // If someone else grabbed a seat I had selected, quietly un-select it
  useEffect(() => {
    if (!seats) return
    setSelected((sel) => sel.filter((id) => seats.find((s) => s.showSeatId === id)?.status === 'AVAILABLE'))
  }, [seats])

  const toggle = (id) => {
    setError('')
    if (selected.includes(id)) return setSelected(selected.filter((x) => x !== id))
    if (selected.length >= MAX_SEATS) return setError(`You can pick up to ${MAX_SEATS} seats per booking.`)
    setSelected([...selected, id])
  }

  const picked = (seats || []).filter((s) => selected.includes(s.showSeatId))
  const total = picked.reduce((sum, s) => sum + Number(s.price), 0)

  const hold = async () => {
    if (!user) return navigate('/login', { state: { from: location } })
    setBusy(true)
    setError('')
    try {
      const booking = await holdSeats(Number(showId), selected)
      navigate(`/checkout/${booking.bookingRef}`)
    } catch (e) {
      setError(errorMessage(e))
      setSelected([])
      load() // show the fresh seat map, including who got there first
    } finally {
      setBusy(false)
    }
  }

  if (!seats) return error ? <Alert>{error}</Alert> : <Loading />

  return (
    <div className="pb-28">
      <h1 className="font-display text-4xl font-bold">Choose your seats</h1>
      <p className="mt-2 text-mute">Seats are held for 10 minutes once you continue.</p>
      <div className="mt-4">
        <Alert>{error}</Alert>
      </div>

      <div className="mt-6">
        <SeatGrid seats={seats} selected={selected} onToggle={toggle} />
      </div>

      <div className="fixed inset-x-0 bottom-0 border-t border-velvet-700 bg-velvet-950/95 backdrop-blur">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-4 py-3">
          <div>
            <p className="font-semibold">
              {picked.length === 0 ? 'No seats picked' : picked.map((s) => s.label).join(', ')}
            </p>
            {picked.length > 0 && <p className="text-sm text-mute">{rupees(total)}</p>}
          </div>
          <button className="btn-primary" onClick={hold} disabled={selected.length === 0 || busy}>
            {!user ? 'Log in to continue' : busy ? 'Holding seats…' : 'Hold seats'}
          </button>
        </div>
      </div>
    </div>
  )
}
