import { createContext, useContext, useEffect, useState } from 'react'
import { getCities } from '../api/services'

const CityContext = createContext(null)

export function CityProvider({ children }) {
  const [cities, setCities] = useState([])
  const [loaded, setLoaded] = useState(false)
  const [cityId, setCityIdState] = useState(() => Number(localStorage.getItem('cityId')) || null)

  useEffect(() => {
    getCities()
      .then((list) => {
        setCities(list)
        // keep the saved city if it still exists, otherwise pick the first one
        setCityIdState((cur) => (list.some((c) => c.id === cur) ? cur : (list[0]?.id ?? null)))
      })
      .catch(() => {})
      .finally(() => setLoaded(true))
  }, [])

  const setCityId = (id) => {
    localStorage.setItem('cityId', id)
    setCityIdState(Number(id))
  }

  const city = cities.find((c) => c.id === cityId) || null

  return (
    <CityContext.Provider value={{ cities, city, cityId, setCityId, loaded }}>
      {children}
    </CityContext.Provider>
  )
}

export const useCity = () => useContext(CityContext)
