import type { LoadState, Student } from '../types'

interface Props {
  students: Student[]
  state: LoadState
  error: string
  selectedId: number | null
  disabled: boolean
  onSelect: (studentId: number) => void
  onRetry: () => void
}

export default function StudentSelector({ students, state, error, selectedId, disabled, onSelect, onRetry }: Props) {
  if (state === 'loading' || state === 'idle') {
    return <p className="status">Loading students…</p>
  }

  if (state === 'error') {
    return (
      <div className="error" role="alert">
        <span>{error}</span>
        <button type="button" onClick={onRetry}>Retry</button>
      </div>
    )
  }

  return (
    <div className="field">
      <label htmlFor="student">Student</label>
      <select
        id="student"
        value={selectedId ?? ''}
        disabled={disabled}
        onChange={(event) => onSelect(Number(event.target.value))}
      >
        <option value="" disabled>Select a student</option>
        {students.map((student) => (
          <option key={student.id} value={student.id}>
            {student.name} {student.surname} ({student.age})
          </option>
        ))}
      </select>
    </div>
  )
}
