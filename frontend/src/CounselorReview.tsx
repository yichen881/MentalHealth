import { useEffect, useState, type FormEvent } from 'react'
import * as api from './api'
import type { CounselorAppointment } from './types'

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '操作失败，请稍后重试'
}

export default function CounselorReview() {
  const [items, setItems] = useState<CounselorAppointment[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [actingId, setActingId] = useState<number | null>(null)
  const [rejectingId, setRejectingId] = useState<number | null>(null)
  const [rejectReason, setRejectReason] = useState('')

  async function load() {
    setLoading(true)
    setError('')
    try {
      setItems(await api.getPendingReviewAppointments())
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function handleApprove(id: number) {
    setActingId(id)
    setError('')
    setSuccess('')
    try {
      const result = await api.approveAppointment(id)
      setSuccess(result.message)
      await load()
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setActingId(null)
    }
  }

  function startReject(id: number) {
    setRejectingId(id)
    setRejectReason('')
    setError('')
    setSuccess('')
  }

  async function handleReject(event: FormEvent<HTMLFormElement>, id: number) {
    event.preventDefault()
    if (!rejectReason.trim()) {
      setError('请填写拒绝理由')
      return
    }
    setActingId(id)
    setError('')
    setSuccess('')
    try {
      const result = await api.rejectAppointment(id, rejectReason.trim())
      setSuccess(result.message)
      setRejectingId(null)
      setRejectReason('')
      await load()
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setActingId(null)
    }
  }

  return (
    <section className="card">
      <div className="section-head">
        <h2>待审核预约</h2>
        <button type="button" className="ghost" onClick={load} disabled={loading}>
          刷新
        </button>
      </div>

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}

      {loading ? (
        <p className="muted">加载中…</p>
      ) : items.length === 0 ? (
        <p className="muted">暂无待审核预约。</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>学生</th>
              <th>预约时间</th>
              <th>事由</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            {items.map((item) => (
              <tr key={item.id}>
                <td>{item.studentName}</td>
                <td>{item.appointmentDate ? `${item.appointmentDate} ${item.timeSlot}` : '—'}</td>
                <td>{item.reason || '—'}</td>
                <td>
                  {rejectingId === item.id ? (
                    <form className="reject-form" onSubmit={(event) => handleReject(event, item.id)}>
                      <input
                        value={rejectReason}
                        onChange={(event) => setRejectReason(event.target.value)}
                        placeholder="请输入拒绝理由"
                      />
                      <div className="row-actions">
                        <button type="submit" className="danger" disabled={actingId === item.id}>
                          确认拒绝
                        </button>
                        <button type="button" className="ghost" onClick={() => setRejectingId(null)}>
                          取消
                        </button>
                      </div>
                    </form>
                  ) : (
                    <div className="row-actions">
                      <button
                        type="button"
                        onClick={() => handleApprove(item.id)}
                        disabled={actingId === item.id}
                      >
                        通过
                      </button>
                      <button
                        type="button"
                        className="danger"
                        onClick={() => startReject(item.id)}
                        disabled={actingId === item.id}
                      >
                        拒绝
                      </button>
                    </div>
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
