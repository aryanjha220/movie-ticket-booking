import { useEffect, useState } from 'react'
import { getMovies, errorMessage } from '../api/services'
import { useCity } from '../context/CityContext'
import MovieCard from '../components/MovieCard'
import Alert from '../components/Alert'
import Loading from '../components/Loading'

export default function Home() {
  const { city, cityId, loaded } = useCity()
  const [movies, setMovies] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!cityId) return
    setMovies(null)
    setError('')
    getMovies(cityId)
      .then(setMovies)
      .catch((e) => setError(errorMessage(e)))
  }, [cityId])

  if (!loaded) return <Loading />

  if (!cityId) {
    return (
      <div className="py-16">
        <h1 className="font-display text-4xl font-bold">No cities yet</h1>
        <p className="mt-3 max-w-prose text-mute">
          The catalog is empty. Log in as an admin and run the demo setup to add a city, a theater and a few showtimes.
        </p>
      </div>
    )
  }

  return (
    <div>
      <h1 className="font-display text-5xl font-extrabold leading-tight sm:text-6xl">
        Now showing in <span className="text-brass-400">{city?.name}</span>
      </h1>
      <p className="mt-3 text-mute">Pick a film, choose a showtime, then hold your seats for ten minutes while you pay.</p>

      <div className="mt-8">
        <Alert>{error}</Alert>
        {!movies && !error && <Loading />}
        {movies && movies.length === 0 && (
          <p className="py-10 text-mute">
            Nothing is playing in {city?.name} yet. An admin can add a show from the Admin page.
          </p>
        )}
        {movies && movies.length > 0 && (
          <div className="grid grid-cols-2 gap-5 md:grid-cols-4">
            {movies.map((m) => (
              <MovieCard key={m.id} movie={m} />
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
