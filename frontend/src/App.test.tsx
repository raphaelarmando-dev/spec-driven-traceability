import { fireEvent, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App.tsx'

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('App', () => {
  it('[REQ-001/AC-1] renders the tool name', () => {
    render(<App />)

    expect(screen.getByRole('heading', { level: 1, name: 'Noisy Boy' })).toBeInTheDocument()
  })

  it('[REQ-007/AC-1] opens the traceability screen from the home page', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => new Response(JSON.stringify({ schemaVersion: 1, nodes: [], edges: [] }))),
    )
    render(<App />)

    fireEvent.click(screen.getByRole('button', { name: 'Graph' }))

    expect(await screen.findByRole('heading', { level: 1, name: 'Traceability' })).toBeInTheDocument()
  })
})
