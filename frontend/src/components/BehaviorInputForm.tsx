import { useEffect, useRef, useState } from 'react'
import type { FormEvent } from 'react'

interface Props {
  disabled: boolean
  submitting: boolean
  error: string | null
  onSubmit: (behaviorRequest: string, notes: string) => Promise<boolean>
}

export default function BehaviorInputForm({ disabled, submitting, error, onSubmit }: Props) {
  const [behaviorRequest, setBehaviorRequest] = useState('')
  const [notes, setNotes] = useState('')
  const [focusPending, setFocusPending] = useState(false)
  const textareaRef = useRef<HTMLTextAreaElement>(null)

  useEffect(() => {
    if (focusPending && !submitting) {
      textareaRef.current?.focus()
      setFocusPending(false)
    }
  }, [focusPending, submitting])

  const locked = disabled || submitting
  const canSubmit = !locked && behaviorRequest.trim() !== ''

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    if (!canSubmit) {
      return
    }
    const succeeded = await onSubmit(behaviorRequest, notes)
    if (succeeded) {
      setBehaviorRequest('')
      setNotes('')
      setFocusPending(true)
    }
  }

  return (
    <form className="form" onSubmit={handleSubmit}>
      <div className="field">
        <label htmlFor="behaviorRequest">Behavior description</label>
        <textarea
          id="behaviorRequest"
          ref={textareaRef}
          rows={4}
          value={behaviorRequest}
          disabled={locked}
          required
          onChange={(event) => setBehaviorRequest(event.target.value)}
        />
      </div>
      <div className="field">
        <label htmlFor="notes">Notes (optional)</label>
        <input
          id="notes"
          type="text"
          value={notes}
          disabled={locked}
          onChange={(event) => setNotes(event.target.value)}
        />
      </div>
      {error && <p className="error" role="alert">{error}</p>}
      <button type="submit" disabled={!canSubmit}>
        {submitting ? (
          <>
            <span className="spinner" aria-hidden="true" />
            Thinking…
          </>
        ) : (
          'Get recommendation'
        )}
      </button>
    </form>
  )
}
