import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import App from './App.tsx'

describe('App', () => {
  it('[REQ-001/AC-1] renders the tool name', () => {
    render(<App />)

    expect(screen.getByRole('heading', { level: 1, name: 'Noisy Boy' })).toBeInTheDocument()
  })
})
