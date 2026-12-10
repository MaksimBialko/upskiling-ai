import type { BehaviorLog, NewBehavior, Student } from './types'

const BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8081').replace(/\/+$/, '')

// Longer than the backend's 60 second LLM timeout, so the backend answers before this fires.
const REQUEST_TIMEOUT_MS = 90_000

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const controller = new AbortController()
  const timer = setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS)

  try {
    let response: Response
    try {
      response = await fetch(BASE_URL + path, { ...init, signal: controller.signal })
    } catch (error) {
      throw new Error(isAbort(error)
        ? 'The request timed out. Please try again.'
        : 'Cannot reach the server. Check that the backend is running.')
    }

    if (!response.ok) {
      let message = `Request failed (${response.status})`
      try {
        const body = await response.json()
        if (body && typeof body.error === 'string') {
          message = body.error
        }
      } catch {
        // body missing or not JSON: keep the status-based message
      }
      throw new Error(message)
    }

    try {
      return (await response.json()) as T
    } catch (error) {
      throw new Error(isAbort(error)
        ? 'The request timed out. Please try again.'
        : 'Unexpected response from the server.')
    }
  } finally {
    clearTimeout(timer)
  }
}

function isAbort(error: unknown): boolean {
  return error instanceof DOMException && error.name === 'AbortError'
}

export function fetchStudents(): Promise<Student[]> {
  return request<Student[]>('/api/students')
}

export function fetchHistory(studentId: number): Promise<BehaviorLog[]> {
  return request<BehaviorLog[]>(`/api/students/${studentId}/logs`)
}

export function submitBehavior(input: NewBehavior): Promise<BehaviorLog> {
  const { studentId, behaviorRequest, notes } = input
  const body: NewBehavior = { studentId, behaviorRequest }
  if (notes && notes.trim() !== '') {
    body.notes = notes
  }
  return request<BehaviorLog>('/api/behavior-logs', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
}
