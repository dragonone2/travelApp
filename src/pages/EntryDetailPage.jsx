import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import dayjs from 'dayjs'
import { fetchEntry, deleteEntry } from '../api/client'
import './EntryDetailPage.css'

function EntryDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [entry, setEntry] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    fetchEntry(id)
      .then(setEntry)
      .catch(() => setError('일기를 불러오지 못했어요.'))
  }, [id])

  async function handleDelete() {
    if (!confirm('이 일기를 삭제할까요?')) return
    await deleteEntry(id)
    navigate('/')
  }

  if (error) return <p className="empty-state error">{error}</p>
  if (!entry) return <p className="empty-state">불러오는 중...</p>

  return (
    <article className="entry-detail">
      {entry.coverPhoto && <img className="entry-detail-cover" src={entry.coverPhoto} alt="" />}

      <div className="entry-detail-header">
        <span className="entry-detail-date">{dayjs(entry.date).format('YYYY년 M월 D일 (ddd)')}</span>
        {entry.mood && <span className="entry-detail-mood">{entry.mood}</span>}
      </div>
      <h1>{entry.title || '제목 없는 일기'}</h1>
      {entry.place && <p className="entry-detail-place">📍 {entry.place}</p>}

      {entry.content && <p className="entry-detail-content">{entry.content}</p>}

      {entry.timeline.length > 0 && (
        <section className="timeline">
          <h2>타임라인</h2>
          <ol className="timeline-list">
            {entry.timeline.map((item) => (
              <li className="timeline-item" key={item.id}>
                <div className="timeline-time">{item.time || '--:--'}</div>
                <div className="timeline-body">
                  {item.photo && <img src={item.photo} alt="" className="timeline-photo" />}
                  {item.text && <p>{item.text}</p>}
                </div>
              </li>
            ))}
          </ol>
        </section>
      )}

      <div className="entry-detail-actions">
        <Link to="/" className="btn btn-sm">
          목록으로
        </Link>
        <Link to={`/entries/${entry.id}/edit`} className="btn btn-sm btn-primary">
          수정
        </Link>
        <button className="btn btn-sm btn-danger" onClick={handleDelete}>
          삭제
        </button>
      </div>
    </article>
  )
}

export default EntryDetailPage
