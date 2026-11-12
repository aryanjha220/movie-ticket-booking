import { createContext, useContext, useState } from 'react'
import api from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('user') || 'null'))

  const save = ({ token, name, role }) => {
    localStorage.setItem('token', token)
    localStorage.setItem('user', JSON.stringify({ name, role }))
    setUser({ name, role })
  }

  const login = async (email, password) =>
    save((await api.post('/auth/login', { email, password })).data)

  const register = async (body) => save((await api.post('/auth/register', body)).data)

  const logout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
