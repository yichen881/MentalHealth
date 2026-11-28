import { useEffect, useState } from 'react'
import * as api from './api'
import type { ApiMessage, AppointmentRecord } from './types'

type Role = 'ROLE_STUDENT' | 'ROLE_COUNSELOR' | 'ROLE_ADMIN'

const STATUS_LABELS: Record<string, string> = {
  PENDING: '待审核',
  APPROVED: '已通过',
  REJECTED: '已拒绝',
  CANCELLED: '已取消',
  COMPLETED: '已完成',
  TIMEOUT: '已超时',
  EXPIRED: '已过期',
}

const CHECKIN_LABELS: Record<string, string> = {
  CHECKED_IN: '已签到',
  NOT_CHECKED: '未到',
}

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '加载失败，请稍后重试'
}

function formatDateTime(value: string | null | undefined): string {
  return value ? value.replace('T', ' ') : '—'
}

function todayString(): string {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

export default function AppointmentDetailPage({
  role,
  appointmentId,
  onBack,
}: {
  role: Role
  appointmentId: number
  onBack: () => void
}) {
  const [item, setItem] = useState<AppointmentRecord | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [reloadKey, setReloadKey] = useState(0)
  const [submitting, setSubmitting] = useState(false)
  const [actionError, setActionError] = useState('')
  const [actionMessage, setActionMessage] = useState('')

  useEffect(() => {
    let cancelled = false

    async function load() {
      setLoading(true)
      setError('')
      try {
        const data =
          role === 'ROLE_STUDENT'
            ? await api.getStudentAppointmentDetail(appointmentId)
            : role === 'ROLE_COUNSELOR'
              ? await api.getCounselorAppointmentDetail(appointmentId)
              : await api.getAdminAppointmentDetail(appointmentId)
        if (!cancelled) setItem(data)
      } catch (err) {
        if (!cancelled) setError(errorMessage(err))
      } finally {
        if (!cancelled) setLoading(false)
      }
    }

    load()
    return () => {
      cancelled = true
    }
  }, [role, appointmentId, reloadKey])

  async function handleAction(action: () => Promise<ApiMessage>) {
    setSubmitting(true)
    setActionError('')
    setActionMessage('')
    try {
      const result = await action()
      setActionMessage(result.message)
      setReloadKey((value) => value + 1)
    } catch (err) {
      setActionError(errorMessage(err))
    } finally {
      setSubmitting(false)
    }
  }

  const status = item?.status || 'UNKNOWN'
  const canHandleCheckin =
    role === 'ROLE_COUNSELOR' && status === 'APPROVED' && item?.appointmentDate === todayString()

  return (
    <section className="card">
      <div className="section-head">
        <h2>预约详情</h2>
        <button type="button" className="ghost" onClick={onBack}>
          返回列表
        </button>
      </div>

      {loading ? (
        <p className="muted">加载中…</p>
      ) : error ? (
        <p className="error">{error}</p>
      ) : item ? (
        <>
          <dl className="detail-grid">
          <div>
            <dt>预约编号</dt>
            <dd>{item.id}</dd>
          </div>
          <div>
            <dt>学生</dt>
            <dd>{item.studentName || '—'}</dd>
          </div>
          <div>
            <dt>咨询师</dt>
            <dd>{item.counselorName || '—'}</dd>
          </div>
          <div>
            <dt>预约时间</dt>
            <dd>{item.appointmentDate ? `${item.appointmentDate} ${item.timeSlot}` : '—'}</dd>
          </div>
          <div>
            <dt>当前状态</dt>
            <dd>
              <span className={`badge badge-${status.toLowerCase()}`}>
                {STATUS_LABELS[status] ?? status}
              </span>
            </dd>
          </div>
          <div>
            <dt>签到状态</dt>
            <dd>{item.checkinStatus ? CHECKIN_LABELS[item.checkinStatus] ?? item.checkinStatus : '—'}</dd>
          </div>
          <div className="detail-wide">
            <dt>咨询事由</dt>
            <dd>{item.reason || '—'}</dd>
          </div>
          {item.rejectReason && (
            <div className="detail-wide">
              <dt>拒绝理由</dt>
              <dd>{item.rejectReason}</dd>
            </div>
          )}
          <div>
            <dt>创建时间</dt>
            <dd>{formatDateTime(item.createTime)}</dd>
          </div>
          <div>
            <dt>更新时间</dt>
            <dd>{formatDateTime(item.updateTime)}</dd>
          </div>
        </dl>

          {canHandleCheckin && (
            <div className="card-actions">
              <button
                type="button"
                onClick={() => handleAction(() => api.checkinAppointment(item.id))}
                disabled={submitting}
              >
                签到
              </button>
              <button
                type="button"
                className="ghost"
                onClick={() => handleAction(() => api.markNoShow(item.id))}
                disabled={submitting}
              >
                标记未到
              </button>
            </div>
          )}
          {actionMessage && <p className="success">{actionMessage}</p>}
          {actionError && <p className="error">{actionError}</p>}
        </>
      ) : null}
    </section>
  )
}
