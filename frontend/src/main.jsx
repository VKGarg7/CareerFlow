import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'
import { warmAuthServer } from './api/auth'

if (!localStorage.getItem('token') && ['/', '/login', '/signup'].includes(window.location.pathname)) {
  void warmAuthServer()
}

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
