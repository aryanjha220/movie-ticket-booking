// Label + control wrapper used by every form
export default function Field({ label, children }) {
  return (
    <label className="block">
      <span className="mb-1 block text-sm text-mute">{label}</span>
      {children}
    </label>
  )
}
