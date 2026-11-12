import { useEffect, useRef, useState } from 'react'

// Counts down to the booking's expiresAt (set by the server) and calls onExpire at zero
export default function HoldCountdown({ expiresAt, onExpire }) {
  const target = new Date(expiresAt).getTime()
  const [left, setLeft] = useState(() => Math.max(0, target - Date.now()))
  const onExpireRef = useRef(onExpire)

  useEffect(() => {
    onExpireRef.current = onExpire
  })

  useEffect(() => {
    const tick = () => {
      const ms = Math.max(0, target - Date.now())
      setLeft(ms)
      if (ms === 0) {
        clearInterval(id)
        onExpireRef.current?.()
      }
    }
    const id = setInterval(tick, 1000)
    tick()
    return () => clearInterval(id)
  }, [target])

  const minutes = String(Math.floor(left / 60000)).padStart(2, '0')
  const seconds = String(Math.floor((left % 60000) / 1000)).padStart(2, '0')

  return (
    <span
      role="timer"
      className={`font-display text-5xl font-bold tabular-nums ${left < 60000 ? 'text-danger' : 'text-brass-300'}`}
    >
      {minutes}:{seconds}
    </span>
  )
}
