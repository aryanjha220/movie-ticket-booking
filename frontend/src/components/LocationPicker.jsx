import { useEffect, useState } from 'react'
import { getScreens, getTheaters } from '../api/services'
import { useCity } from '../context/CityContext'
import Field from './Field'

// Cascading City -> Theater (-> Screen) dropdowns for the admin forms.
// value = { cityId, theaterId, screenId }; onChange receives a partial update.
export default function LocationPicker({ withScreen = false, value, onChange }) {
  const { cities } = useCity()
  const [theaters, setTheaters] = useState([])
  const [screens, setScreens] = useState([])

  useEffect(() => {
    setTheaters([])
    if (value.cityId) getTheaters(value.cityId).then(setTheaters).catch(() => {})
  }, [value.cityId])

  useEffect(() => {
    setScreens([])
    if (withScreen && value.theaterId) getScreens(value.theaterId).then(setScreens).catch(() => {})
  }, [value.theaterId, withScreen])

  return (
    <>
      <Field label="City">
        <select
          className="input w-full"
          required
          value={value.cityId}
          onChange={(e) => onChange({ cityId: e.target.value, theaterId: '', screenId: '' })}
        >
          <option value="">Choose a city</option>
          {cities.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
      </Field>

      <Field label="Theater">
        <select
          className="input w-full"
          required
          value={value.theaterId}
          onChange={(e) => onChange({ theaterId: e.target.value, screenId: '' })}
          disabled={!value.cityId}
        >
          <option value="">Choose a theater</option>
          {theaters.map((t) => (
            <option key={t.id} value={t.id}>
              {t.name}
            </option>
          ))}
        </select>
      </Field>

      {withScreen && (
        <Field label="Screen">
          <select
            className="input w-full"
            required
            value={value.screenId}
            onChange={(e) => onChange({ screenId: e.target.value })}
            disabled={!value.theaterId}
          >
            <option value="">Choose a screen</option>
            {screens.map((s) => (
              <option key={s.id} value={s.id}>
                {s.name}
              </option>
            ))}
          </select>
        </Field>
      )}
    </>
  )
}
