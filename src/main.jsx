import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route } from 'react-router'
import './index.css'
import App from './App.jsx'
import HomePage from './pages/HomePage.jsx'
import EntryFormPage from './pages/EntryFormPage.jsx'
import EntryDetailPage from './pages/EntryDetailPage.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<App />}>
          <Route index element={<HomePage />} />
          <Route path="new" element={<EntryFormPage />} />
          <Route path="entries/:id" element={<EntryDetailPage />} />
          <Route path="entries/:id/edit" element={<EntryFormPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)
