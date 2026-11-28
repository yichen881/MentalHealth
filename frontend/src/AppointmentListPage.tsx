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

type Role = 'ROLE_STUDENT' | 'ROLE_COUNSELOR' | 'ROLE_ADMIN'

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '加载失败，请稍后重试'
}

export default function AppointmentListPage({
  role,
  version = 0,
  onSelect,
  onCancel,
}: {
  role: Role
  version?: number
  onSelect: (id: number) => void
  onCancel?: (id: number) => void
}) {
  const [items, setItems] = useState<AppointmentRecord[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let cancelled = false

    async function load() {
      setLoading(true)
      setError('')
      try {
        let data: AppointmentRecord[]
        if (role === 'ROLE_STUDENT') {
          const list = await api.getAppointments()
          data = list.map((item) => ({
            id: item.id,
            studentName: null,
            counselorName: item.counselorName,
            reason: item.reason,
            status: item.displayStatus || item.status,
            appointmentDate: item.appointmentDate,
            timeSlot: item.timeSlot,
            createTime: item.createTime,
          }))
        } else if (role === 'ROLE_COUNSELOR') {
          data = await api.getCounselorAppointments()
        } else {
          data = await api.getAllAppointments()
        }
        if (!cancelled) {
          setItems(data)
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
  }, [role, version, reloadKey])

  const title =
    role === 'ROLE_STUDENT' ? '我的预约' : role === 'ROLE_COUNSELOR' ? '我的预约记录' : '全站预约列表'
  const showStudentColumn = role !== 'ROLE_STUDENT'
  const showCounselorColumn = role !== 'ROLE_COUNSELOR'

  return (
    <section className="card">
      <div className="section-head">
        <h2>{title}</h2>
        <button
          type="button"
          className="ghost"
          onClick={() => setReloadKey((key) => key + 1)}
          disabled={loading}
        >
          刷新
        </button>
      </div>

      {loading ? (
        <p className="muted">加载中…</p>
      ) : error ? (
        <p className="error">{error}</p>
      ) : items.length === 0 ? (
        <p className="muted">
          {role === 'ROLE_STUDENT' ? '还没有预约记录，先提交一个吧。' : '暂无预约记录。'}
        </p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              {showStudentColumn && <th>学生</th>}
              {showCounselorColumn && <th>咨询师</th>}
              <th>预约时间</th>
              <th>状态</th>
              <th>事由</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            {items.map((item) => {
              const status = item.status || 'UNKNOWN'
              return (
                <tr key={item.id}>
                  {showStudentColumn && <td>{item.studentName || '—'}</td>}
                  {showCounselorColumn && <td>{item.counselorName || '—'}</td>}
                  <td>{item.appointmentDate ? `${item.appointmentDate} ${item.timeSlot}` : '—'}</td>
                  <td>
                    <span className={`badge badge-${status.toLowerCase()}`}>
                      {STATUS_LABELS[status] ?? status}
                    </span>
                  </td>
                  <td>{item.reason || '—'}</td>
                  <td>
                    <div className="row-actions">
                      <button type="button" className="ghost" onClick={() => onSelect(item.id)}>
                        查看详情
                      </button>
                      {role === 'ROLE_STUDENT' && status === 'PENDING' && onCancel && (
                        <button type="button" className="danger" onClick={() => onCancel(item.id)}>
                          取消预约
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      )}
    </section>
  )
}
