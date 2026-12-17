import { useEffect, useRef, useState } from 'react'
import { fetchHistory, fetchStudents, submitBehavior } from './api'
import BehaviorInputForm from './components/BehaviorInputForm'
import ChatHistory from './components/ChatHistory'
import StudentSelector from './components/StudentSelector'
import type { BehaviorLog, LoadState, Student } from './types'

function messageOf(error: unknown): string {
  return error instanceof Error ? error.message : 'Something went wrong.'
}

export default function App() {
  const [students, setStudents] = useState<Student[]>([])
  const [studentsState, setStudentsState] = useState<LoadState>('loading')
  const [studentsError, setStudentsError] = useState('')
  const [studentsReload, setStudentsReload] = useState(0)

  const [selectedId, setSelectedId] = useState<number | null>(null)
  const selectedIdRef = useRef<number | null>(null)

  const [history, setHistory] = useState<BehaviorLog[]>([])
  const [historyState, setHistoryState] = useState<LoadState>('idle')
  const [historyError, setHistoryError] = useState('')
  const [historyReload, setHistoryReload] = useState(0)

  const [submitting, setSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState<string | null>(null)

  useEffect(() => {
    let cancelled = false
    setStudentsState('loading')
    fetchStudents()
      .then((list) => {
        if (!cancelled) {
          setStudents(list)
          setStudentsState('ready')
        }
      })
      .catch((error) => {
        if (!cancelled) {
          setStudentsError(messageOf(error))
          setStudentsState('error')
        }
      })
    return () => {
      cancelled = true
    }
  }, [studentsReload])

  useEffect(() => {
    selectedIdRef.current = selectedId
    setHistory([])
    if (selectedId === null) {
      setHistoryState('idle')
      return
    }
    let cancelled = false
    setHistoryState('loading')
    fetchHistory(selectedId)
      .then((entries) => {
        if (!cancelled) {
          setHistory(entries)
          setHistoryState('ready')
        }
      })
      .catch((error) => {
        if (!cancelled) {
          setHistoryError(messageOf(error))
          setHistoryState('error')
        }
      })
    return () => {
      cancelled = true
    }
  }, [selectedId, historyReload])

  function handleSelect(studentId: number) {
    setSubmitError(null)
    setSelectedId(studentId)
  }

  async function handleSubmit(behaviorRequest: string, notes: string): Promise<boolean> {
    const studentId = selectedId
    if (studentId === null) {
      return false
    }
    setSubmitting(true)
    setSubmitError(null)
    try {
      const created = await submitBehavior({ studentId, behaviorRequest, notes })
      if (selectedIdRef.current === studentId) {
        setHistory((previous) => [created, ...previous.filter((entry) => entry.id !== created.id)])
        setHistoryState('ready')
        fetchHistory(studentId)
          .then((entries) => {
            if (selectedIdRef.current === studentId) {
              setHistory(entries)
            }
          })
          .catch(() => {
            // keep the entry that was just added; a failed background refresh is not shown
          })
      }
      return true
    } catch (error) {
      setSubmitError(messageOf(error))
      return false
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="app">
      <h1>Behavior Assistant</h1>

      <StudentSelector
        students={students}
        state={studentsState}
        error={studentsError}
        selectedId={selectedId}
        disabled={submitting}
        onSelect={handleSelect}
        onRetry={() => setStudentsReload((n) => n + 1)}
      />

      <section aria-label="History">
        <ChatHistory
          studentSelected={selectedId !== null}
          state={historyState}
          error={historyError}
          entries={history}
          onRetry={() => setHistoryReload((n) => n + 1)}
        />
      </section>

      <BehaviorInputForm
        key={selectedId ?? 'none'}
        disabled={selectedId === null}
        submitting={submitting}
        error={submitError}
        onSubmit={handleSubmit}
      />
    </main>
  )
}
