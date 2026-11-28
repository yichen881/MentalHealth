export interface AuthResponse {
  authenticated: boolean
  username: string | null
  role: string | null
}

export interface Counselor {
  id: number
  username: string
  title: string | null
  expertise: string | null
  bio: string | null
  avatar: string | null
}

export interface Schedule {
  id: number
  date: string
  timeSlot: string
  status: string
}

export interface Appointment {
  id: number
  counselorName: string
  reason: string | null
  status: string
  displayStatus: string
  rejectReason: string | null
  appointmentDate: string | null
  timeSlot: string | null
  createTime: string | null
  expired: boolean
}

export interface ApiMessage {
  message: string
}

export interface CounselorAppointment {
  id: number
  studentId: number
  studentName: string
  reason: string | null
  status: string
  appointmentDate: string | null
  timeSlot: string | null
  createTime: string | null
}

export interface AppointmentRecord {
  id: number
  studentName: string | null
  counselorName: string | null
  reason: string | null
  status: string
  appointmentDate: string | null
  timeSlot: string | null
  createTime: string | null
  rejectReason?: string | null
  checkinStatus?: string | null
  updateTime?: string | null
}
