import { useEffect, useState } from 'react'
import { adminAddShow, errorMessage, getMovies } from '../../api/services'
import { useForm } from '../../hooks/useForm'
import Field from '../../components/Field'
import Alert from '../../components/Alert'
import LocationPicker from '../../components/LocationPicker'

export default function AddShow() {
  const { values, setValues, bind } = useForm({
    cityId: '', theaterId: '', screenId: '', movieId: '', startTime: '', basePrice: 200, format: '2D',
  })
  const [movies, setMovies] = useState([])
  const [msg, setMsg] = useState({ type: '', text: '' })
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    getMovies().then(setMovies).catch(() => {})
  }, [])

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setMsg({ type: '', text: '' })
    try {
      await adminAddShow({
        movieId: Number(values.movieId),
        screenId: Number(values.screenId),
        startTime: values.startTime,
        basePrice: Number(values.basePrice),
        format: values.format,
      })
      setMsg({ type: 'success', text: 'Show created. Seats were generated with Regular, Premium and Recliner prices.' })
    } catch (err) {
      setMsg({ type: 'error', text: errorMessage(err) })
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} className="space-y-4">
      <h2 className="font-display text-2xl font-bold">Schedule a show</h2>
      <Alert type={msg.type || 'info'}>{msg.text}</Alert>

      <LocationPicker withScreen value={values} onChange={(patch) => setValues((v) => ({ ...v, ...patch }))} />

      <Field label="Movie">
        <select className="input w-full" required {...bind('movieId')}>
          <option value="">Choose a movie</option>
          {movies.map((m) => (
            <option key={m.id} value={m.id}>
              {m.title}
            </option>
          ))}
        </select>
      </Field>
      <Field label="Start time">
        <input type="datetime-local" className="input w-full" required {...bind('startTime')} />
      </Field>
      <Field label="Base price in rupees (Premium ×1.5, Recliner ×2)">
        <input type="number" min="1" className="input w-full" required {...bind('basePrice')} />
      </Field>
      <Field label="Format">
        <select className="input w-full" {...bind('format')}>
          <option>2D</option>
          <option>3D</option>
          <option>IMAX</option>
        </select>
      </Field>
      <button className="btn-primary w-full" disabled={busy}>
        {busy ? 'Creating…' : 'Create show'}
      </button>
    </form>
  )
}
