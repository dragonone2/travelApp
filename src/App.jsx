import { Link, Outlet } from 'react-router'
import './App.css'

function App() {
  return (
    <div className="app-shell">
      <header className="topbar">
        <Link to="/" className="brand">
          ✈️ 여행일지
        </Link>
        <Link to="/new" className="btn btn-primary">
          + 새 일기
        </Link>
      </header>
      <main className="content">
        <Outlet />
      </main>
    </div>
  )
}

export default App
