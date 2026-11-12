import { useState } from 'react'

// Tiny form helper: bind('title') gives { value, onChange } for an input
export function useForm(initial) {
  const [values, setValues] = useState(initial)
  const bind = (key) => ({
    value: values[key],
    onChange: (e) => setValues((v) => ({ ...v, [key]: e.target.value })),
  })
  return { values, setValues, bind }
}
