import { useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { getMovies, getShows, errorMessage } from '../api/services'
import { useCity } from '../context/CityContext'
import { fmtTime, nextDays, rupees, toISODate } from '../utils/format'
import Alert from '../components/Alert'
import Loading from '../components/Loading'

export default function MovieDetails() {
  const { id } = useParams()
  const { city, cityId } = useCity()
  const days = useMemo(() => nextDays(7), [])
  const [dayIdx, setDayIdx] = useState(0)
  const [movie, setMovie] = useState(null) // null = loading, false = not found
  const [shows, setShows] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    getMovies()
      .then((list) => setMovie(list.find((m) => String(m.id) === id) ?? false))
      .catch((e) => setError(errorMessage(e)))
  }, [id])

  useEffect(() => {
    if (!cityId) return
    setShows(null)
    getShows(id, cityId, toISODate(days[dayIdx]))
      .then(setShows)
      .catch((e) => setError(errorMessage(e)))
  }, [id, cityId, dayIdx, days])

  // Group the flat list of shows by theater
  const byTheater = useMemo(() => {
    const groups = {}
    ;(shows || []).forEach((s) => {
      ;(groups[s.theaterId] ||= { name: s.theaterName, address: s.address, slots: [] }).slots.push(s)
    })
    return Object.values(groups)
  }, [shows])

  if (movie === false) return <p className="py-16 text-mute">We couldn’t find that movie. <Link to="/" className="text-brass-300 underline">Back to movies</Link></p>
  if (!movie) return error ? <Alert>{error}</Alert> : <Loading />

  const facts = [movie.language, movie.genre, movie.durationMinutes && `${movie.durationMinutes} min`].filter(Boolean)

  return (
    <div>
      <h1 className="font-display text-5xl font-extrabold leading-tight">{movie.title}</h1>
      {facts.length > 0 && <p className="mt-2 text-mute">{facts.join(', ')}</p>}
      {movie.description && <p className="mt-4 max-w-prose text-mute">{movie.description}</p>}

      <h2 className="mt-10 font-display text-2xl font-bold">Showtimes in {city?.name}</h2>

      <div className="mt-4 flex gap-2 overflow-x-auto pb-2" role="tablist" aria-label="Pick a date">
        {days.map((d, i) => (
          <button
            key={i}
            role="tab"
            aria-selected={i === dayIdx}
            onClick={() => setDayIdx(i)}
            className={`shrink-0 rounded-2xl border px-4 py-2 text-center transition ${
              i === dayIdx
                ? 'border-brass-400 bg-brass-400 text-velvet-950'
                : 'border-velvet-700 text-ink hover:border-brass-400'
            }`}
          >
            <span className="block text-sm">{i === 0 ? 'Today' : d.toLocaleDateString('en-IN', { weekday: 'short' })}</span>
            <span className="block font-display text-xl font-bold">{d.getDate()}</span>
          </button>
        ))}
      </div>

      <div className="mt-6 space-y-4">
        <Alert>{error}</Alert>
        {!shows && !error && <Loading />}
        {shows && byTheater.length === 0 && (
          <p className="py-6 text-mute">No shows on this date. Try another day.</p>
        )}
        {byTheater.map((t) => (
          <section key={t.name} className="rounded-2xl border border-velvet-700 bg-velvet-900 p-5">
            <h3 className="font-display text-xl font-semibold">{t.name}</h3>
            {t.address && <p className="text-sm text-mute">{t.address}</p>}
            <div className="mt-4 flex flex-wrap gap-3">
              {t.slots.map((s) => (
                <Link
                  key={s.showId}
                  to={`/shows/${s.showId}/seats`}
                  className="rounded-lg border border-ok/60 px-4 py-2 text-center transition hover:bg-ok/10"
                >
                  <span className="block font-semibold text-ok">{fmtTime(s.startTime)}</span>
                  <span className="block text-xs text-mute">
                    {[s.format, `from ${rupees(s.basePrice)}`].filter(Boolean).join(', ')}
                  </span>
                </Link>
              ))}
            </div>
          </section>
        ))}
      </div>
    </div>
  )
}
