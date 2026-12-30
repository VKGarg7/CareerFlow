import { expect, it, vi } from 'vitest'
import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter, useNavigate } from 'react-router-dom'
import { WorkspaceProvider, useWorkspace } from './WorkspaceContext'
import { getWorkspaces } from '../api/workspace'

vi.mock('../api/workspace', () => ({ getWorkspaces: vi.fn() }))

function Session() {
  const navigate = useNavigate()
  const { activeWorkspaceId } = useWorkspace()
  return <button onClick={() => {
    localStorage.setItem('token', 'test-session')
    navigate('/dashboard')
  }}>{activeWorkspaceId || 'Login'}</button>
}

it('loads the default workspace after login without a page refresh', async () => {
  localStorage.clear()
  getWorkspaces.mockResolvedValue({ data: [{ id: 42, isDefault: true }] })
  render(<MemoryRouter initialEntries={['/login']}>
    <WorkspaceProvider><Session /></WorkspaceProvider>
  </MemoryRouter>)
  expect(getWorkspaces).not.toHaveBeenCalled()
  fireEvent.click(screen.getByText('Login'))
  await screen.findByText('42')
  expect(localStorage.getItem('cf_active_workspace')).toBe('42')
  expect(getWorkspaces).toHaveBeenCalledTimes(1)
  localStorage.clear()
})
