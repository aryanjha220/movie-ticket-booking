import { Link } from 'react-router-dom'
import { posterStyle } from '../utils/format'

export default function MovieCard({ movie }) {
  const meta = [movie.language, movie.genre].filter(Boolean).join(', ')
  return (
    <Link to={`/movies/${movie.id}`} className="block rounded-2xl">
      <div
        className="relative aspect-[2/3] overflow-hidden rounded-2xl ring-1 ring-velvet-700 transition hover:ring-brass-400"
        style={movie.posterUrl ? undefined : posterStyle(movie.title)}
      >
        {movie.posterUrl ? (
          <img src={movie.posterUrl} alt="" className="h-full w-full object-cover" />
        ) : (
          <span
            aria-hidden="true"
            className="absolute left-4 top-2 font-display text-8xl font-extrabold text-white/15"
          >
            {movie.title.charAt(0)}
          </span>
        )}
        <div className="absolute inset-x-0 bottom-0 bg-linear-to-t from-velvet-950 via-velvet-950/70 to-transparent p-4 pt-14">
          <h3 className="font-display text-xl font-bold leading-tight">{movie.title}</h3>
          {meta && <p className="mt-1 text-sm text-mute">{meta}</p>}
        </div>
      </div>
    </Link>
  )
}
