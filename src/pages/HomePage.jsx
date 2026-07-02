import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import dayjs from 'dayjs'
import { fetchEntries, deleteEntry } from '../api/client'
import './HomePage.css'

function HomePage() {
  const [entries, setEntries] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    load()
  }, [])

  async function load() {
    try {
      setLoading(true)
      const data = await fetchEntries()
      setEntries(data)
    } catch {
      setError('일기 목록을 불러오지 못했어요. 서버가 켜져 있는지 확인해주세요.')
    } finally {
      setLoading(false)
    }
  }

  async function handleDelete(id) {
    if (!confirm('이 일기를 삭제할까요?')) return
    await deleteEntry(id)
    setEntries((prev) => prev.filter((e) => e.id !== id))
  }

  if (loading) return <p className="empty-state">불러오는 중...</p>
  if (error) return <p className="empty-state error">{error}</p>

  if (entries.length === 0) {
    return (
      <div className="empty-state">
        <p>아직 작성한 여행 일기가 없어요.</p>
        <Link to="/new" className="btn btn-primary" style={{ marginTop: 16 }}>
          첫 일기 쓰러 가기
        </Link>
      </div>
    )
  }

  return (
    <div className="entry-list">
      {entries.map((entry) => (
        <div className="entry-card" key={entry.id}>
          {entry.coverPhoto && (
            <Link to={`/entries/${entry.id}`}>
              <img className="entry-card-cover" src={entry.coverPhoto} alt="" />
            </Link>
          )}
          <div className="entry-card-body">
            <div className="entry-card-meta">
              <span className="entry-card-date">{dayjs(entry.date).format('YYYY.MM.DD (ddd)')}</span>
              {entry.mood && <span className="entry-card-mood">{entry.mood}</span>}
            </div>
            <Link to={`/entries/${entry.id}`} className="entry-card-title">
              <h3>{entry.title || '제목 없는 일기'}</h3>
            </Link>
            {entry.place && <p className="entry-card-place">📍 {entry.place}</p>}
            {entry.content && <p className="entry-card-excerpt">{entry.content.slice(0, 90)}</p>}
            {entry.timeline.length > 0 && (
              <p className="entry-card-timeline-count">🕒 타임라인 {entry.timeline.length}개</p>
            )}
            <div className="entry-card-actions">
              <Link to={`/entries/${entry.id}/edit`} className="btn btn-sm">
                수정
              </Link>
              <button className="btn btn-sm btn-danger" onClick={() => handleDelete(entry.id)}>
                삭제
              </button>
            </div>
          </div>
        </div>
      ))}
    </div>
  )
}

export default HomePage
