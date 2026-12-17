import type { BehaviorLog, LoadState } from '../types'

interface Props {
  studentSelected: boolean
  state: LoadState
  error: string
  entries: BehaviorLog[]
  onRetry: () => void
}

const dateFormat = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' })

function formatDay(day: string): string {
  const date = new Date(day)
  return Number.isNaN(date.getTime()) ? day : dateFormat.format(date)
}

export default function ChatHistory({ studentSelected, state, error, entries, onRetry }: Props) {
  if (!studentSelected) {
    return <p className="status">Select a student to see their history.</p>
  }

  if (state === 'loading' || state === 'idle') {
    return <p className="status">Loading history…</p>
  }

  if (state === 'error') {
    return (
      <div className="error" role="alert">
        <span>{error}</span>
        <button type="button" onClick={onRetry}>Retry</button>
      </div>
    )
  }

  if (entries.length === 0) {
    return <p className="status">No entries yet for this student.</p>
  }

  return (
    <ul className="history">
      {entries.map((entry) => (
        <li key={entry.id} className="entry">
          <time className="entry-day" dateTime={entry.day}>{formatDay(entry.day)}</time>
          <p className="message">{entry.behaviorRequest}</p>
          <p className="recommendation">{entry.recommendation}</p>
          {entry.notes && entry.notes.trim() !== '' && <span className="tag">{entry.notes}</span>}
        </li>
      ))}
    </ul>
  )
}
