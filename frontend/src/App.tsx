import { useCallback, useEffect, useState, type FormEvent } from 'react'
import * as api from './api'
import AppointmentCancelPage from './AppointmentCancelPage'
import AppointmentDetailPage from './AppointmentDetailPage'
import AppointmentListPage from './AppointmentListPage'
import CounselorReview from './CounselorReview'
import CounselorSchedules from './CounselorSchedules'
import type { Counselor, Schedule } from './types'

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '操作失败，请稍后重试'
}

export default function App() {
  const [checking, setChecking] = useState(true)
  const [username, setUsername] = useState<string | null>(null)
  const [role, setRole] = useState<string | null>(null)
  const [version, setVersion] = useState(0)
  const [detailId, setDetailId] = useState<number | null>(null)
  const [cancelId, setCancelId] = useState<number | null>(null)

  useEffect(() => {
    api
      .getMe()
      .then((me) => {
        if (me.authenticated) {
          setUsername(me.username)
          setRole(me.role)
        }
      })
      .finally(() => setChecking(false))
  }, [])

  async function handleLogout() {
    await api.logout().catch(() => undefined)
    setUsername(null)
    setRole(null)
    setDetailId(null)
    setCancelId(null)
  }

  if (checking) {
    return <div className="page-center muted">加载中…</div>
  }

  if (!username) {
    return (
      <LoginView
        onLoggedIn={(name, userRole) => {
          setUsername(name)
          setRole(userRole)
        }}
      />
    )
  }

  return (
    <div className="app">
      <header className="topbar">
        <h1>心理咨询预约</h1>
        <div className="user-box">
          <span>
            {username}
            {role ? `（${role.replace('ROLE_', '')}）` : ''}
          </span>
          <button type="button" className="ghost" onClick={handleLogout}>
            退出登录
          </button>
        </div>
      </header>

      {cancelId !== null && role === 'ROLE_STUDENT' ? (
        <main>
          <AppointmentCancelPage
            appointmentId={cancelId}
            onBack={() => setCancelId(null)}
            onCancelled={() => setVersion((value) => value + 1)}
          />
        </main>
      ) : detailId !== null &&
        (role === 'ROLE_STUDENT' || role === 'ROLE_COUNSELOR' || role === 'ROLE_ADMIN') ? (
        <main>
          <AppointmentDetailPage
            role={role}
            appointmentId={detailId}
            onBack={() => setDetailId(null)}
          />
        </main>
      ) : role === 'ROLE_STUDENT' ? (
        <main className="layout">
          <BookingPanel onBooked={() => setVersion((value) => value + 1)} />
          <AppointmentListPage
            role="ROLE_STUDENT"
            version={version}
            onSelect={setDetailId}
            onCancel={setCancelId}
          />
        </main>
      ) : role === 'ROLE_COUNSELOR' ? (
        <main className="stack">
          <CounselorReview />
          <CounselorSchedules />
          <AppointmentListPage role="ROLE_COUNSELOR" onSelect={setDetailId} />
        </main>
      ) : role === 'ROLE_ADMIN' ? (
        <main>
          <AppointmentListPage role="ROLE_ADMIN" onSelect={setDetailId} />
        </main>
      ) : (
        <p className="notice">当前账号暂无可操作页面。</p>
      )}
    </div>
  )
}

function LoginView({ onLoggedIn }: { onLoggedIn: (username: string, role: string) => void }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!username.trim() || !password) {
      setError('请输入用户名和密码')
      return
    }
    setSubmitting(true)
    setError('')
    try {
      const result = await api.login(username.trim(), password)
      onLoggedIn(result.username ?? username.trim(), result.role ?? '')
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="page-center">
      <form className="card login-card" onSubmit={handleSubmit}>
        <h2>心理预约系统</h2>
        <p className="muted">使用学生账号登录后即可预约咨询</p>
        <label>
          用户名
          <input
            value={username}
            onChange={(event) => setUsername(event.target.value)}
            autoComplete="username"
          />
        </label>
        <label>
          密码
          <input
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            autoComplete="current-password"
          />
        </label>
        {error && <p className="error">{error}</p>}
        <button type="submit" disabled={submitting}>
          {submitting ? '登录中…' : '登录'}
        </button>
      </form>
    </div>
  )
}

function BookingPanel({ onBooked }: { onBooked: () => void }) {
  const [counselors, setCounselors] = useState<Counselor[]>([])
  const [schedules, setSchedules] = useState<Schedule[]>([])
  const [counselorId, setCounselorId] = useState('')
  const [scheduleId, setScheduleId] = useState('')
  const [reason, setReason] = useState('')
  const [loadingSchedules, setLoadingSchedules] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const loadSchedules = useCallback(async (id: number) => {
    setLoadingSchedules(true)
    try {
      const list = await api.getSchedules(id)
      setSchedules(list)
      return list
    } finally {
      setLoadingSchedules(false)
    }
  }, [])

  useEffect(() => {
    api
      .getCounselors()
      .then(setCounselors)
      .catch((err) => setError(errorMessage(err)))
  }, [])

  async function handleCounselorChange(value: string) {
    setCounselorId(value)
    setScheduleId('')
    setSchedules([])
    setError('')
    setSuccess('')
    if (!value) {
      return
    }
    try {
      await loadSchedules(Number(value))
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!scheduleId) {
      setError('请选择预约时段')
      return
    }
    setSubmitting(true)
    setError('')
    setSuccess('')
    try {
      const result = await api.createAppointment(Number(scheduleId), reason.trim())
      setSuccess(result.message)
      setScheduleId('')
      setReason('')
      await loadSchedules(Number(counselorId))
      onBooked()
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="card">
      <h2>提交预约</h2>
      <form className="form" onSubmit={handleSubmit}>
        <label>
          咨询师
          <select value={counselorId} onChange={(event) => handleCounselorChange(event.target.value)}>
            <option value="">请选择咨询师</option>
            {counselors.map((counselor) => (
              <option key={counselor.id} value={counselor.id}>
                {counselor.username}
                {counselor.title ? ` · ${counselor.title}` : ''}
              </option>
            ))}
          </select>
        </label>

        <label>
          预约时段
          <select
            value={scheduleId}
            onChange={(event) => setScheduleId(event.target.value)}
            disabled={!counselorId || loadingSchedules}
          >
            <option value="">
              {loadingSchedules ? '加载中…' : schedules.length ? '请选择时段' : '暂无可预约时段'}
            </option>
            {schedules.map((schedule) => (
              <option key={schedule.id} value={schedule.id}>
                {schedule.date} {schedule.timeSlot}
              </option>
            ))}
          </select>
        </label>

        <label>
          咨询事由
          <textarea
            rows={3}
            value={reason}
            onChange={(event) => setReason(event.target.value)}
            placeholder="简单描述你的困扰（选填）"
          />
        </label>

        {error && <p className="error">{error}</p>}
        {success && <p className="success">{success}</p>}

        <button type="submit" disabled={submitting}>
          {submitting ? '提交中…' : '提交预约'}
        </button>
      </form>
    </section>
  )
}


