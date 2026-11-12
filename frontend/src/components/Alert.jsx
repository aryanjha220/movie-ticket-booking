const TONE = {
  error: 'border-danger/40 bg-danger/10 text-danger',
  success: 'border-ok/40 bg-ok/10 text-ok',
  info: 'border-brass-400/40 bg-brass-400/10 text-brass-300',
}

export default function Alert({ type = 'error', children }) {
  if (!children) return null
  return (
    <p role={type === 'error' ? 'alert' : 'status'} className={`rounded-lg border px-4 py-3 text-sm ${TONE[type]}`}>
      {children}
    </p>
  )
}
