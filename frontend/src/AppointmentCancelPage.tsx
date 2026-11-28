import { useEffect, useState } from 'react'
import * as api from './api'
import type { AppointmentRecord } from './types'

const STATUS_LABELS: Record<string, string> = {
  PENDING: '待审核',
  APPROVED: '已通过',
  REJECTED: '已拒绝',
  CANCELLED: '已取消',
  COMPLETED: '已完成',
  TIMEOUT: '已超时',
  EXPIRED: '已过期',
}

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '操作失败，请稍后重试'
}

export default function AppointmentCancelPage({
  appointmentId,
  onBack,
  onCancelled,
}: {
  appointmentId: number
  onBack: () => void
  onCancelled: () => void
}) {
  const [item, setItem] = useState<AppointmentRecord | null>(null)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    let cancelled = false

    async function load() {
      setLoading(true)
      setError('')
      try {
        const data = await api.getStudentAppointmentDetail(appointmentId)
        if (!cancelled) {
          setItem(data)
        }
      } catch (err) {
        if (!cancelled) {
          setError(errorMessage(err))
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }

    load()
    return () => {
      cancelled = true
    }
  }, [appointmentId])

  async function handleCancel() {
    if (!item) {
      return
    }
    setSubmitting(true)
    setError('')
    try {
      const result = await api.cancelAppointment(item.id)
      setSuccess(result.message)
      setItem({ ...item, status: 'CANCELLED' })
      onCancelled()
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setSubmitting(false)
    }
  }

  const status = item?.status ?? 'UNKNOWN'
  const cancellable = item?.status === 'PENDING' && !success

  return (
    <section className="card">
      <div className="section-head">
        <h2>取消预约</h2>
        <button type="button" className="ghost" onClick={onBack}>
          返回列表
        </button>
      </div>

      {loading ? (
        <p className="muted">加载中…</p>
      ) : !item ? (
        <p className="error">{error || '预约不存在或无权操作'}</p>
      ) : (
        <>
          <dl className="detail-grid">
            <div>
              <dt>预约编号</dt>
              <dd>{item.id}</dd>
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
            <div className="detail-wide">
              <dt>咨询事由</dt>
              <dd>{item.reason || '—'}</dd>
            </div>
          </dl>

          {error && <p className="error">{error}</p>}
          {success && <p className="success">{success}</p>}

          {cancellable ? (
            <>
              <p className="warning">取消后该预约时段将释放给其他同学，操作不可撤销。</p>
              <div className="card-actions">
                <button type="button" className="danger" onClick={handleCancel} disabled={submitting}>
                  {submitting ? '取消中…' : '确认取消预约'}
                </button>
                <button type="button" className="ghost" onClick={onBack} disabled={submitting}>
                  暂不取消
                </button>
              </div>
            </>
          ) : !success ? (
            <p className="muted">只有待审核的预约可以取消。</p>
          ) : (
            <div className="card-actions">
              <button type="button" onClick={onBack}>
                返回列表
              </button>
            </div>
          )}
        </>
      )}
    </section>
  )
}
