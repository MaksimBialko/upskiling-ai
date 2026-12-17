export interface Student {
  id: number
  name: string
  surname: string
  age: number
  sex: string
}

export interface BehaviorLog {
  id: number
  behaviorRequest: string
  recommendation: string
  day: string
  notes: string | null
}

export interface NewBehavior {
  studentId: number
  behaviorRequest: string
  notes?: string
}

export type LoadState = 'idle' | 'loading' | 'ready' | 'error'
