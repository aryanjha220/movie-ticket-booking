import { NavLink, Outlet } from 'react-router-dom'

const TABS = [
  { to: '/admin', label: 'Add show', end: true },
  { to: '/admin/movie', label: 'Add movie' },
  { to: '/admin/theater', label: 'Add theater' },
  { to: '/admin/screen', label: 'Add screen' },
]

export default function AdminLayout() {
  return (
    <div>
      <h1 className="font-display text-4xl font-bold">Admin</h1>
      <nav className="mt-4 flex flex-wrap gap-1 border-b border-velvet-800 pb-3" aria-label="Admin sections">
        {TABS.map((t) => (
          <NavLink
            key={t.to}
            to={t.to}
            end={t.end}
            className={({ isActive }) =>
              `rounded-full px-4 py-1.5 text-sm transition ${
                isActive ? 'bg-brass-400 text-velvet-950' : 'text-mute hover:text-ink'
              }`
            }
          >
            {t.label}
          </NavLink>
        ))}
      </nav>
      <div className="mx-auto mt-8 max-w-lg">
        <Outlet />
      </div>
    </div>
  )
}
