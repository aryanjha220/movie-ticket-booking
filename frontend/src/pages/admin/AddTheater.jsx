import { useState } from 'react'
import { adminAddTheater, errorMessage } from '../../api/services'
import { useCity } from '../../context/CityContext'
import { useForm } from '../../hooks/useForm'
import Field from '../../components/Field'
import Alert from '../../components/Alert'

export default function AddTheater() {
  const { cities } = useCity()
  const { values, setValues, bind } = useForm({ cityId: '', name: '', address: '' })
  const [msg, setMsg] = useState({ type: '', text: '' })
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setMsg({ type: '', text: '' })
    try {
      await adminAddTheater({ name: values.name, address: values.address, cityId: Number(values.cityId) })
      setMsg({ type: 'success', text: `${values.name} was added. Next, add a screen to it.` })
      setValues((v) => ({ ...v, name: '', address: '' }))
    } catch (err) {
      setMsg({ type: 'error', text: errorMessage(err) })
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} className="space-y-4">
      <h2 className="font-display text-2xl font-bold">Add a theater</h2>
      <Alert type={msg.type || 'info'}>{msg.text}</Alert>
      <Field label="City">
        <select className="input w-full" required {...bind('cityId')}>
          <option value="">Choose a city</option>
          {cities.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
      </Field>
      <Field label="Theater name">
        <input className="input w-full" required {...bind('name')} />
      </Field>
      <Field label="Address">
        <input className="input w-full" {...bind('address')} />
      </Field>
      <button className="btn-primary w-full" disabled={busy}>
        {busy ? 'Adding…' : 'Add theater'}
      </button>
    </form>
  )
}
