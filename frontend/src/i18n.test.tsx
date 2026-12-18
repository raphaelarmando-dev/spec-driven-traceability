import { fireEvent, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App.tsx'

beforeEach(() => {
  vi.stubGlobal(
    'fetch',
    vi.fn(async () => new Response(JSON.stringify({ schemaVersion: 1, nodes: [], edges: [] }))),
  )
})

afterEach(() => {
  localStorage.clear()
  vi.unstubAllGlobals()
})

describe('language', () => {
  it('[REQ-016/AC-1] switches the interface between English and Portuguese', async () => {
    render(<App />)

    fireEvent.click(screen.getByRole('button', { name: 'PT-BR' }))
    fireEvent.click(screen.getByRole('button', { name: 'Grafo' }))

    expect(await screen.findByRole('heading', { level: 1, name: 'Rastreabilidade' })).toBeInTheDocument()
    expect(document.documentElement.lang).toBe('pt-BR')
  })

  it('[REQ-016/AC-2] remembers the chosen language', () => {
    const first = render(<App />)
    fireEvent.click(screen.getByRole('button', { name: 'PT-BR' }))
    first.unmount()

    render(<App />)

    expect(screen.getByRole('button', { name: 'Grafo' })).toBeInTheDocument()
  })
})
