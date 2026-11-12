import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { errorMessage } from '../api/services'
import { useAuth } from '../context/AuthContext'
import { useForm } from '../hooks/useForm'
import Field from '../components/Field'
import Alert from '../components/Alert'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const { values, bind } = useForm({ email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      await login(values.email, values.password)
      navigate(location.state?.from?.pathname || '/', { replace: true })
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} className="mx-auto max-w-sm space-y-4">
      <h1 className="font-display text-4xl font-bold">Log in</h1>
      <Alert>{error}</Alert>
      <Field label="Email">
        <input type="email" className="input w-full" required autoComplete="email" {...bind('email')} />
      </Field>
      <Field label="Password">
        <input type="password" className="input w-full" required autoComplete="current-password" {...bind('password')} />
      </Field>
      <button className="btn-primary w-full" disabled={busy}>
        {busy ? 'Logging in…' : 'Log in'}
      </button>
      <p className="text-center text-sm text-mute">
        New here? <Link to="/register" className="text-brass-300 underline">Create an account</Link>
      </p>
    </form>
  )
}
