import axios from 'axios'

const api = axios.create({ baseURL: '/api' })

export const fetchEntries = () => api.get('/entries').then((r) => r.data)
export const fetchEntry = (id) => api.get(`/entries/${id}`).then((r) => r.data)
export const createEntry = (payload) => api.post('/entries', payload).then((r) => r.data)
export const updateEntry = (id, payload) => api.put(`/entries/${id}`, payload).then((r) => r.data)
export const deleteEntry = (id) => api.delete(`/entries/${id}`)

export async function uploadPhoto(file) {
  const form = new FormData()
  form.append('photo', file)
  const { data } = await api.post('/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return data.url
}

export function photoUrl(path) {
  if (!path) return ''
  return path.startsWith('http') ? path : path
}
