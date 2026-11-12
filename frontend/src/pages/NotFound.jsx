import { Link } from 'react-router-dom'

export default function NotFound() {
  return (
    <div className="py-16">
      <h1 className="font-display text-4xl font-bold">We couldn’t find that page</h1>
      <Link to="/" className="btn-outline mt-6">
        Back to movies
      </Link>
    </div>
  )
}
