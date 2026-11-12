const STATE_STYLE = {
  AVAILABLE: 'border-mute/60 text-ink hover:border-brass-400 hover:bg-velvet-800',
  SELECTED: 'border-brass-400 bg-brass-400 font-semibold text-velvet-950',
  HELD: 'border-dashed border-velvet-600 text-velvet-600 cursor-not-allowed',
  BOOKED: 'border-velvet-800 bg-velvet-800 text-velvet-700 cursor-not-allowed',
}
const STATE_LABEL = {
  AVAILABLE: 'available',
  SELECTED: 'selected',
  HELD: 'being held by someone else',
  BOOKED: 'sold',
}
const TIER = { REGULAR: 'Regular', PREMIUM: 'Premium', RECLINER: 'Recliner' }

export default function SeatGrid({ seats, selected, onToggle }) {
  // Group seats by row letter. A seat labelled "A5" is row "A", number "5".
  const rows = {}
  seats.forEach((s) => {
    const row = s.label.replace(/\d+$/, '')
    ;(rows[row] ||= []).push(s)
  })

  let lastType = null
  return (
    <div>
      <div className="overflow-x-auto pb-2">
        <div className="mx-auto w-max min-w-full px-2">
          {/* The screen */}
          <div
            aria-hidden="true"
            className="mx-auto mb-1 h-10 w-3/4 rounded-t-[100%] border-t-4 border-brass-400/70"
          />
          <p className="mb-8 text-center text-sm text-mute">Screen is this way</p>

          {Object.entries(rows).map(([row, rowSeats]) => {
            const type = rowSeats[0].type
            const showHeading = type !== lastType
            lastType = type
            return (
              <div key={row}>
                {showHeading && (
                  <p className="mb-2 mt-6 text-center text-sm font-medium text-mute">
                    {TIER[type]}, {Number(rowSeats[0].price).toLocaleString('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 })}
                  </p>
                )}
                <div className="mb-1.5 flex items-center justify-center gap-1.5">
                  <span className="w-5 text-right text-xs text-mute">{row}</span>
                  {rowSeats.map((s) => {
                    const isSelected = selected.includes(s.showSeatId)
                    const state = isSelected ? 'SELECTED' : s.status
                    return (
                      <button
                        key={s.showSeatId}
                        type="button"
                        disabled={s.status !== 'AVAILABLE'}
                        aria-pressed={isSelected}
                        aria-label={`Seat ${s.label}, ${STATE_LABEL[state]}`}
                        onClick={() => onToggle(s.showSeatId)}
                        className={`h-8 w-8 rounded-t-xl rounded-b-sm border text-xs transition ${STATE_STYLE[state]}`}
                      >
                        {s.label.slice(row.length)}
                      </button>
                    )
                  })}
                </div>
              </div>
            )
          })}
        </div>
      </div>

      <ul className="mt-8 flex flex-wrap justify-center gap-x-6 gap-y-2 text-sm text-mute">
        <Legend swatch="border-mute/60" text="Available" />
        <Legend swatch="border-brass-400 bg-brass-400" text="Your pick" />
        <Legend swatch="border-dashed border-velvet-600" text="Held by someone" />
        <Legend swatch="border-velvet-800 bg-velvet-800" text="Sold" />
      </ul>
    </div>
  )
}

function Legend({ swatch, text }) {
  return (
    <li className="flex items-center gap-2">
      <span aria-hidden="true" className={`inline-block h-4 w-4 rounded-t-md rounded-b-xs border ${swatch}`} />
      {text}
    </li>
  )
}
