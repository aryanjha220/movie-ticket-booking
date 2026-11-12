import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { errorMessage } from '../api/services'
import { useAuth } from '../context/AuthContext'
import { useForm } from '../hooks/useForm'
import Field from '../components/Field'
import Alert from '../components/Alert'

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const { values, bind } = useForm({ name: '', email: '', password: '', phone: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      await register(values)
      navigate(location.state?.from?.pathname || '/', { replace: true })
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} className="mx-auto max-w-sm space-y-4">
      <h1 className="font-display text-4xl font-bold">Create your account</h1>
      <Alert>{error}</Alert>
      <Field label="Name">
        <input className="input w-full" required autoComplete="name" {...bind('name')} />
      </Field>
      <Field label="Email">
        <input type="email" className="input w-full" required autoComplete="email" {...bind('email')} />
      </Field>
      <Field label="Password (at least 8 characters)">
        <input type="password" className="input w-full" required minLength={8} autoComplete="new-password" {...bind('password')} />
      </Field>
      <Field label="Phone (optional)">
        <input type="tel" className="input w-full" autoComplete="tel" {...bind('phone')} />
      </Field>
      <button className="btn-primary w-full" disabled={busy}>
        {busy ? 'Creating account…' : 'Create account'}
      </button>
      <p className="text-center text-sm text-mute">
        Already registered? <Link to="/login" className="text-brass-300 underline">Log in</Link>
      </p>
    </form>
  )
}
