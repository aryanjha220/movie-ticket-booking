import { useState } from 'react'
import { adminAddScreen, errorMessage } from '../../api/services'
import { useForm } from '../../hooks/useForm'
import Field from '../../components/Field'
import Alert from '../../components/Alert'
import LocationPicker from '../../components/LocationPicker'

export default function AddScreen() {
  const { values, setValues, bind } = useForm({ cityId: '', theaterId: '', name: '', rows: 10, seatsPerRow: 10 })
  const [msg, setMsg] = useState({ type: '', text: '' })
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setMsg({ type: '', text: '' })
    try {
      await adminAddScreen({
        name: values.name,
        theaterId: Number(values.theaterId),
        rows: Number(values.rows),
        seatsPerRow: Number(values.seatsPerRow),
      })
      setMsg({ type: 'success', text: `${values.name} was added with ${values.rows * values.seatsPerRow} seats.` })
      setValues((v) => ({ ...v, name: '' }))
    } catch (err) {
      setMsg({ type: 'error', text: errorMessage(err) })
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} className="space-y-4">
      <h2 className="font-display text-2xl font-bold">Add a screen</h2>
      <Alert type={msg.type || 'info'}>{msg.text}</Alert>
      <LocationPicker value={values} onChange={(patch) => setValues((v) => ({ ...v, ...patch }))} />
      <Field label="Screen name">
        <input className="input w-full" required placeholder="Audi 2" {...bind('name')} />
      </Field>
      <div className="grid grid-cols-2 gap-4">
        <Field label="Rows (max 26)">
          <input type="number" min="1" max="26" className="input w-full" required {...bind('rows')} />
        </Field>
        <Field label="Seats per row (max 30)">
          <input type="number" min="1" max="30" className="input w-full" required {...bind('seatsPerRow')} />
        </Field>
      </div>
      <p className="text-sm text-mute">
        The front 40% of rows are Regular, the next 40% Premium, and the back rows Recliner.
      </p>
      <button className="btn-primary w-full" disabled={busy}>
        {busy ? 'Adding…' : 'Add screen'}
      </button>
    </form>
  )
}
