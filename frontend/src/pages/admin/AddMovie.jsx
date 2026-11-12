import { useState } from 'react'
import { adminAddMovie, errorMessage } from '../../api/services'
import { useForm } from '../../hooks/useForm'
import Field from '../../components/Field'
import Alert from '../../components/Alert'

const EMPTY = {
  title: '', language: '', genre: '', durationMinutes: '', description: '', posterUrl: '', releaseDate: '',
}

export default function AddMovie() {
  const { values, setValues, bind } = useForm(EMPTY)
  const [msg, setMsg] = useState({ type: '', text: '' })
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setMsg({ type: '', text: '' })
    try {
      await adminAddMovie({
        ...values,
        durationMinutes: values.durationMinutes ? Number(values.durationMinutes) : null,
        releaseDate: values.releaseDate || null, // empty string would fail date parsing
        posterUrl: values.posterUrl || null,
      })
      setMsg({ type: 'success', text: `“${values.title}” was added.` })
      setValues(EMPTY)
    } catch (err) {
      setMsg({ type: 'error', text: errorMessage(err) })
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} className="space-y-4">
      <h2 className="font-display text-2xl font-bold">Add a movie</h2>
      <Alert type={msg.type || 'info'}>{msg.text}</Alert>
      <Field label="Title">
        <input className="input w-full" required {...bind('title')} />
      </Field>
      <div className="grid grid-cols-2 gap-4">
        <Field label="Language">
          <input className="input w-full" {...bind('language')} />
        </Field>
        <Field label="Genre">
          <input className="input w-full" {...bind('genre')} />
        </Field>
      </div>
      <div className="grid grid-cols-2 gap-4">
        <Field label="Duration in minutes">
          <input type="number" min="1" className="input w-full" {...bind('durationMinutes')} />
        </Field>
        <Field label="Release date">
          <input type="date" className="input w-full" {...bind('releaseDate')} />
        </Field>
      </div>
      <Field label="Poster image link or path, e.g. /posters/devara.jpg (optional)">
        <input className="input w-full" {...bind('posterUrl')} />
      </Field>
      <Field label="Description">
        <textarea rows={3} className="input w-full" {...bind('description')} />
      </Field>
      <button className="btn-primary w-full" disabled={busy}>
        {busy ? 'Adding…' : 'Add movie'}
      </button>
    </form>
  )
}
