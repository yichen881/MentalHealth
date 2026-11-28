import { useCallback, useEffect, useState, type FormEvent } from 'react'
import * as api from './api'
import type { Schedule } from './types'

const STATUS_LABELS: Record<string, string> = {
  FREE: '可预约',
  BOOKED: '已预约',
  EXPIRED: '已过期',
}

const STATUS_BADGES: Record<string, string> = {
  FREE: 'badge-approved',
  BOOKED: 'badge-pending',
  EXPIRED: 'badge-timeout',
}

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '操作失败，请稍后重试'
}

function todayString(): string {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

export default function CounselorSchedules() {
  const [schedules, setSchedules] = useState<Schedule[]>([])
  const [slots, setSlots] = useState<string[]>([])
  const [date, setDate] = useState(todayString())
  const [timeSlot, setTimeSlot] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [deletingId, setDeletingId] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const load = useCallback(async () => {
    setLoading(true)
    try {
      setSchedules(await api.getCounselorSchedules())
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    api
      .getTimeSlots()
      .then((list) => {
        setSlots(list)
        setTimeSlot((current) => current || list[0] || '')
      })
      .catch((err) => setError(errorMessage(err)))
    load()
  }, [load])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!date || !timeSlot) {
      setError('请选择日期和时段')
      return
    }
    setSubmitting(true)
    setError('')
    setSuccess('')
    try {
      const result = await api.createSchedule(date, timeSlot)
      setSuccess(result.message)
      await load()
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setSubmitting(false)
    }
  }

  async function handleDelete(id: number) {
    setDeletingId(id)
    setError('')
    setSuccess('')
    try {
      const result = await api.deleteSchedule(id)
      setSuccess(result.message)
      await load()
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setDeletingId(null)
    }
  }

  return (
    <section className="card">
      <div className="section-head">
        <h2>我的档期</h2>
        <button type="button" className="ghost" onClick={load} disabled={loading}>
          刷新
        </button>
      </div>

      <form className="form" onSubmit={handleSubmit}>
        <label>
          日期
          <input type="date" min={todayString()} value={date} onChange={(event) => setDate(event.target.value)} />
        </label>
        <label>
          时段
          <select value={timeSlot} onChange={(event) => setTimeSlot(event.target.value)}>
            {slots.map((slot) => (
              <option key={slot} value={slot}>
                {slot}
              </option>
            ))}
          </select>
        </label>
        <button type="submit" disabled={submitting}>
          {submitting ? '添加中…' : '添加档期'}
        </button>
      </form>

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}

      {loading ? (
        <p className="muted">加载中…</p>
      ) : schedules.length === 0 ? (
        <p className="muted">暂无档期，请先添加。</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>日期</th>
              <th>时段</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            {schedules.map((schedule) => (
              <tr key={schedule.id}>
                <td>{schedule.date}</td>
                <td>{schedule.timeSlot}</td>
                <td>
                  <span className={`badge ${STATUS_BADGES[schedule.status] ?? 'badge-timeout'}`}>
                    {STATUS_LABELS[schedule.status] ?? schedule.status}
                  </span>
                </td>
                <td>
                  {schedule.status === 'FREE' ? (
                    <button
                      type="button"
                      className="danger"
                      onClick={() => handleDelete(schedule.id)}
                      disabled={deletingId === schedule.id}
                    >
                      {deletingId === schedule.id ? '删除中…' : '删除'}
                    </button>
                  ) : (
                    '—'
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
