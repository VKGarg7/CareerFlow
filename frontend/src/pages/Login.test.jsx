import { describe, it, expect, vi, beforeEach } from 'vitest'
import { act, render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import Login from './Login'
import { login } from '../api/auth'

vi.mock('../api/auth', () => ({
  login: vi.fn(),
  oauthLoginUrl: vi.fn((provider) => `http://oauth/${provider}`),
}))

const renderLogin = (url = '/login') =>
  render(
    <MemoryRouter initialEntries={[url]}>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/dashboard" element={<div>Dashboard page</div>} />
      </Routes>
    </MemoryRouter>
  )

const fillAndSubmit = () => {
  fireEvent.change(screen.getByPlaceholderText('you@example.com'), {
    target: { value: 'jane@example.com' },
  })
  fireEvent.change(screen.getByPlaceholderText('••••••••'), {
    target: { value: 'secret123' },
  })
  fireEvent.click(screen.getByRole('button', { name: /sign in/i }))
}

describe('Login', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    localStorage.clear()
  })

  it('logs in, stores the token and role, and navigates to the dashboard', async () => {
    login.mockResolvedValue({ data: { token: 'jwt-abc', role: 'USER' } })
    renderLogin()

    fillAndSubmit()

    await waitFor(() => expect(screen.getByText('Dashboard page')).toBeTruthy())
    expect(login).toHaveBeenCalledWith({ email: 'jane@example.com', password: 'secret123' })
    expect(localStorage.getItem('token')).toBe('jwt-abc')
    expect(localStorage.getItem('role')).toBe('USER')
  })

  it('shows the server error message when login fails', async () => {
    login.mockRejectedValue({ response: { data: { message: 'Invalid email or password' } } })
    renderLogin()

    fillAndSubmit()

    await waitFor(() => expect(screen.getByText('Invalid email or password')).toBeTruthy())
    expect(localStorage.getItem('token')).toBeNull()
  })

  it('shows progress during a cold start and lets the user retry after timeout', async () => {
    vi.useFakeTimers()
    try {
      let rejectRequest
      login.mockImplementationOnce(() => new Promise((_, reject) => { rejectRequest = reject }))
      renderLogin()
      fillAndSubmit()
      act(() => vi.advanceTimersByTime(4000))
      expect(screen.getByRole('status').textContent).toContain('Still signing in')
      await act(async () => rejectRequest({ code: 'ECONNABORTED' }))
      expect(screen.queryByRole('status')).toBeNull()
      expect(screen.getByText(/server took too long/)).toBeTruthy()
      expect(screen.getByRole('button', { name: /sign in/i }).disabled).toBe(false)
      expect(login).toHaveBeenCalledTimes(1)
    } finally {
      vi.useRealTimers()
    }
  })

  it('does not store an invalid session if the host returns a splash page', async () => {
    login.mockResolvedValue({ data: '<html>Starting up</html>' })
    renderLogin()
    fillAndSubmit()
    await screen.findByText('Login failed. Please try again.')
    expect(localStorage.getItem('token')).toBeNull()
  })

  it('falls back to a generic error message when the server gives none', async () => {
    login.mockRejectedValue(new Error('network down'))
    renderLogin()

    fillAndSubmit()

    await waitFor(() => expect(screen.getByText('Login failed. Please try again.')).toBeTruthy())
  })

  it('shows an error passed via the ?error query param (OAuth failure redirect)', () => {
    renderLogin('/login?error=Social sign-in failed. Please try again.')

    expect(screen.getByText('Social sign-in failed. Please try again.')).toBeTruthy()
  })

  it('toggles password visibility', () => {
    renderLogin()
    const passwordInput = screen.getByPlaceholderText('••••••••')
    expect(passwordInput.type).toBe('password')

    fireEvent.click(passwordInput.parentElement.querySelector('button[type="button"]'))

    expect(passwordInput.type).toBe('text')
  })
})
