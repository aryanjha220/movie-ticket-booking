export default function Loading({ children = 'Loading…' }) {
  return (
    <p role="status" className="py-16 text-center text-mute">
      {children}
    </p>
  )
}
