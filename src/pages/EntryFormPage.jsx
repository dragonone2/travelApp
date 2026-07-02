import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import dayjs from 'dayjs'
import { createEntry, updateEntry, fetchEntry, uploadPhoto } from '../api/client'
import './EntryFormPage.css'

const MOODS = ['😄', '🙂', '😐', '😢', '😍', '😴']

function emptyTimelineItem() {
  return { time: '', text: '', photo: '' }
}

function EntryFormPage() {
  const { id } = useParams()
  const isEdit = Boolean(id)
  const navigate = useNavigate()

  const [date, setDate] = useState(dayjs().format('YYYY-MM-DD'))
  const [title, setTitle] = useState('')
  const [place, setPlace] = useState('')
  const [mood, setMood] = useState('')
  const [content, setContent] = useState('')
  const [coverPhoto, setCoverPhoto] = useState('')
  const [timeline, setTimeline] = useState([])
  const [saving, setSaving] = useState(false)
  const [loading, setLoading] = useState(isEdit)

  useEffect(() => {
    if (!isEdit) return
    fetchEntry(id).then((entry) => {
      setDate(entry.date)
      setTitle(entry.title)
      setPlace(entry.place)
      setMood(entry.mood)
      setContent(entry.content)
      setCoverPhoto(entry.coverPhoto)
      setTimeline(entry.timeline.map(({ time, text, photo }) => ({ time, text, photo })))
      setLoading(false)
    })
  }, [id, isEdit])

  async function handleCoverUpload(e) {
    const file = e.target.files?.[0]
    if (!file) return
    const url = await uploadPhoto(file)
    setCoverPhoto(url)
  }

  function addTimelineItem() {
    setTimeline((prev) => [...prev, emptyTimelineItem()])
  }

  function updateTimelineItem(idx, patch) {
    setTimeline((prev) => prev.map((item, i) => (i === idx ? { ...item, ...patch } : item)))
  }

  async function handleTimelinePhoto(idx, e) {
    const file = e.target.files?.[0]
    if (!file) return
    const url = await uploadPhoto(file)
    updateTimelineItem(idx, { photo: url })
  }

  function removeTimelineItem(idx) {
    setTimeline((prev) => prev.filter((_, i) => i !== idx))
  }

  function moveTimelineItem(idx, dir) {
    setTimeline((prev) => {
      const next = [...prev]
      const target = idx + dir
      if (target < 0 || target >= next.length) return prev
      ;[next[idx], next[target]] = [next[target], next[idx]]
      return next
    })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setSaving(true)
    const payload = {
      date,
      title,
      place,
      mood,
      content,
      coverPhoto,
      timeline: timeline.filter((item) => item.time || item.text || item.photo),
    }
    try {
      const saved = isEdit ? await updateEntry(id, payload) : await createEntry(payload)
      navigate(`/entries/${saved.id}`)
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <p className="empty-state">불러오는 중...</p>

  return (
    <form className="entry-form" onSubmit={handleSubmit}>
      <h1>{isEdit ? '일기 수정' : '새 여행 일기'}</h1>

      <div className="form-row">
        <label>
          날짜
          <input type="date" value={date} onChange={(e) => setDate(e.target.value)} required />
        </label>
        <label className="mood-picker-label">
          기분
          <div className="mood-picker">
            {MOODS.map((m) => (
              <button
                type="button"
                key={m}
                className={`mood-btn ${mood === m ? 'active' : ''}`}
                onClick={() => setMood(mood === m ? '' : m)}
              >
                {m}
              </button>
            ))}
          </div>
        </label>
      </div>

      <label>
        제목
        <input
          type="text"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          placeholder="오늘 하루를 한 줄로 표현한다면?"
        />
      </label>

      <label>
        장소
        <input
          type="text"
          value={place}
          onChange={(e) => setPlace(e.target.value)}
          placeholder="예: 오사카, 도톤보리"
        />
      </label>

      <label>
        대표 사진
        <input type="file" accept="image/*" onChange={handleCoverUpload} />
        {coverPhoto && (
          <div className="cover-preview-wrap">
            <img src={coverPhoto} alt="" className="cover-preview" />
            <button type="button" className="btn btn-sm" onClick={() => setCoverPhoto('')}>
              제거
            </button>
          </div>
        )}
      </label>

      <label>
        일기 내용
        <textarea
          rows={6}
          value={content}
          onChange={(e) => setContent(e.target.value)}
          placeholder="오늘 있었던 일을 자유롭게 적어보세요."
        />
      </label>

      <section className="timeline-editor">
        <div className="timeline-editor-header">
          <h2>타임라인 (선택)</h2>
          <button type="button" className="btn btn-sm" onClick={addTimelineItem}>
            + 시간대 추가
          </button>
        </div>

        {timeline.length === 0 && <p className="timeline-editor-empty">시간대별 기록이 필요하면 추가해보세요.</p>}

        {timeline.map((item, idx) => (
          <div className="timeline-editor-item" key={idx}>
            <div className="timeline-editor-item-top">
              <input
                type="time"
                value={item.time}
                onChange={(e) => updateTimelineItem(idx, { time: e.target.value })}
              />
              <div className="timeline-editor-item-actions">
                <button type="button" className="btn btn-sm" onClick={() => moveTimelineItem(idx, -1)}>
                  ↑
                </button>
                <button type="button" className="btn btn-sm" onClick={() => moveTimelineItem(idx, 1)}>
                  ↓
                </button>
                <button type="button" className="btn btn-sm btn-danger" onClick={() => removeTimelineItem(idx)}>
                  삭제
                </button>
              </div>
            </div>
            <textarea
              rows={2}
              placeholder="이 시간에 있었던 일"
              value={item.text}
              onChange={(e) => updateTimelineItem(idx, { text: e.target.value })}
            />
            <input type="file" accept="image/*" onChange={(e) => handleTimelinePhoto(idx, e)} />
            {item.photo && <img src={item.photo} alt="" className="timeline-editor-photo" />}
          </div>
        ))}
      </section>

      <div className="entry-form-actions">
        <button type="submit" className="btn btn-primary" disabled={saving}>
          {saving ? '저장 중...' : '저장하기'}
        </button>
      </div>
    </form>
  )
}

export default EntryFormPage
