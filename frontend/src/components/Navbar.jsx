import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCity } from '../context/CityContext'

export default function Navbar() {
  const { user, logout } = useAuth()
  const { cities, cityId, setCityId } = useCity()
  const navigate = useNavigate()

  const link = ({ isActive }) =>
    `rounded-full px-3 py-1.5 text-sm transition ${
      isActive ? 'bg-velvet-800 text-brass-300' : 'text-mute hover:text-ink'
    }`

  return (
    <header className="sticky top-0 z-20 border-b border-velvet-800 bg-velvet-950/90 backdrop-blur">
      <div className="mx-auto flex max-w-6xl flex-wrap items-center gap-3 px-4 py-3">
        <Link to="/" className="font-display text-2xl font-extrabold tracking-tight text-brass-400">
          Marquee
        </Link>

        {cities.length > 0 && (
          <label>
            <span className="sr-only">City</span>
            <select
              className="input py-1.5 text-sm"
              value={cityId ?? ''}
              onChange={(e) => {
                setCityId(e.target.value)
                navigate('/')
              }}
            >
              {cities.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </label>
        )}

        <nav className="ml-auto flex items-center gap-1">
          {user?.role === 'ADMIN' && (
            <NavLink to="/admin" className={link}>
              Admin
            </NavLink>
          )}
          {user ? (
            <>
              <NavLink to="/my-bookings" className={link}>
                My bookings
              </NavLink>
              <span className="hidden px-2 text-sm text-mute sm:inline">{user.name}</span>
              <button
                className="btn-ghost"
                onClick={() => {
                  logout()
                  navigate('/')
                }}
              >
                Log out
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login" className={link}>
                Log in
              </NavLink>
              <Link to="/register" className="btn-primary px-4 py-1.5 text-sm">
                Sign up
              </Link>
            </>
          )}
        </nav>
      </div>
    </header>
  )
}
