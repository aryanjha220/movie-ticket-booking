import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// UX guard only. The real security is the backend checking the signed JWT on every call.
export default function ProtectedRoute({ role, children }) {
  const { user } = useAuth()
  const location = useLocation()
  if (!user) return <Navigate to="/login" state={{ from: location }} replace />
  if (role && user.role !== role) return <Navigate to="/" replace />
  return children
}
