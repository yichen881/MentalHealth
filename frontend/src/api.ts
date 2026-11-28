import type {
  ApiMessage,
  Appointment,
  AppointmentRecord,
  AuthResponse,
  Counselor,
  CounselorAppointment,
  Schedule,
} from './types'

const CSRF_HEADER = 'X-XSRF-TOKEN'

function readCsrfToken(): string {
  const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/)
  return match ? decodeURIComponent(match[1]) : ''
}

async function ensureCsrfToken(): Promise<string> {
  let token = readCsrfToken()
  if (!token) {
    // 通过一个 GET 请求让后端写入 XSRF-TOKEN Cookie
    await fetch('/api/auth/me', { credentials: 'include' }).catch(() => undefined)
    token = readCsrfToken()
  }
  return token
}

async function request<T>(url: string, options: RequestInit = {}): Promise<T> {
  const method = (options.method ?? 'GET').toUpperCase()
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined),
  }

  if (method !== 'GET' && method !== 'HEAD' && method !== 'OPTIONS') {
    const token = await ensureCsrfToken()
    if (token) {
      headers[CSRF_HEADER] = token
    }
  }

  const response = await fetch(url, {
    credentials: 'include',
    ...options,
    method,
    headers,
  })

  if (!response.ok) {
    const body = (await response.json().catch(() => null)) as { message?: string } | null
    throw new Error(body?.message ?? `请求失败（${response.status}）`)
  }

  return (await response.json()) as T
}

export function login(username: string, password: string): Promise<AuthResponse> {
  return request<AuthResponse>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  })
}

export function logout(): Promise<ApiMessage> {
  return request<ApiMessage>('/api/auth/logout', { method: 'POST' })
}

export async function getMe(): Promise<AuthResponse> {
  const response = await fetch('/api/auth/me', { credentials: 'include' })
  if (!response.ok) {
    return { authenticated: false, username: null, role: null }
  }
  return (await response.json()) as AuthResponse
}

export function getCounselors(): Promise<Counselor[]> {
  return request<Counselor[]>('/api/counselors')
}

export function getSchedules(counselorId: number): Promise<Schedule[]> {
  return request<Schedule[]>(`/api/counselors/${counselorId}/schedules`)
}

export function getAppointments(): Promise<Appointment[]> {
  return request<Appointment[]>('/api/appointments')
}

export function createAppointment(scheduleId: number, reason: string): Promise<ApiMessage> {
  return request<ApiMessage>('/api/appointments', {
    method: 'POST',
    body: JSON.stringify({ scheduleId, reason }),
  })
}

export function getPendingReviewAppointments(): Promise<CounselorAppointment[]> {
  return request<CounselorAppointment[]>('/api/counselor/appointments/pending')
}

export function approveAppointment(id: number): Promise<ApiMessage> {
  return request<ApiMessage>(`/api/counselor/appointments/${id}/approve`, { method: 'POST' })
}

export function rejectAppointment(id: number, reason: string): Promise<ApiMessage> {
  return request<ApiMessage>(`/api/counselor/appointments/${id}/reject`, {
    method: 'POST',
    body: JSON.stringify({ reason }),
  })
}

export function getCounselorAppointments(): Promise<AppointmentRecord[]> {
  return request<AppointmentRecord[]>('/api/counselor/appointments')
}

export function getAllAppointments(): Promise<AppointmentRecord[]> {
  return request<AppointmentRecord[]>('/api/admin/appointments')
}

export function getStudentAppointmentDetail(id: number): Promise<AppointmentRecord> {
  return request<AppointmentRecord>(`/api/appointments/${id}`)
}

export function cancelAppointment(id: number): Promise<ApiMessage> {
  return request<ApiMessage>(`/api/appointments/${id}/cancel`, { method: 'POST' })
}

export function getCounselorAppointmentDetail(id: number): Promise<AppointmentRecord> {
  return request<AppointmentRecord>(`/api/counselor/appointments/${id}`)
}

export function getCounselorSchedules(): Promise<Schedule[]> {
  return request<Schedule[]>('/api/counselor/schedules')
}

export function getTimeSlots(): Promise<string[]> {
  return request<string[]>('/api/counselor/schedules/slots')
}

export function createSchedule(date: string, timeSlot: string): Promise<ApiMessage> {
  return request<ApiMessage>('/api/counselor/schedules', {
    method: 'POST',
    body: JSON.stringify({ date, timeSlot }),
  })
}

export function deleteSchedule(id: number): Promise<ApiMessage> {
  return request<ApiMessage>(`/api/counselor/schedules/${id}`, { method: 'DELETE' })
}

export function checkinAppointment(id: number): Promise<ApiMessage> {
  return request<ApiMessage>(`/api/counselor/appointments/${id}/checkin`, { method: 'POST' })
}

export function markNoShow(id: number): Promise<ApiMessage> {
  return request<ApiMessage>(`/api/counselor/appointments/${id}/no-show`, { method: 'POST' })
}

export function getAdminAppointmentDetail(id: number): Promise<AppointmentRecord> {
  return request<AppointmentRecord>(`/api/admin/appointments/${id}`)
}
