import { render, screen, within } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { TraceGraph } from '../graph/types.ts'
import Home from './Home.tsx'

const graph: TraceGraph = {
  schemaVersion: 1,
  nodes: [
    { id: 'REQ-001', type: 'requirement', title: 'Read', status: 'approved' },
    { id: 'REQ-001/AC-1', type: 'criterion', text: 'a', covered: true },
    { id: 'REQ-001/AC-2', type: 'criterion', text: 'b', covered: false },
    { id: 'TASK-001', type: 'task', title: 'Reader', status: 'done' },
  ],
  edges: [],
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('Home', () => {
  it('[REQ-007/AC-1] shows the real counts and coverage of the repository', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => new Response(JSON.stringify(graph))))
    render(<Home onOpenGraph={() => {}} />)

    const stats = await screen.findByLabelText('Repository status')
    expect(within(stats).getByText('requirements').nextSibling).toHaveTextContent('1')
    expect(within(stats).getByText('tasks').nextSibling).toHaveTextContent('1')
    expect(within(stats).getByText(/1\/2 criteria \(50%\)/)).toBeInTheDocument()
  })

  it('[REQ-007/AC-1] still works when the API is not available', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => new Response('', { status: 500 })))
    render(<Home onOpenGraph={() => {}} />)

    expect(await screen.findByText('repository offline')).toBeInTheDocument()
    expect(screen.getByRole('heading', { level: 1, name: 'Noisy Boy' })).toBeInTheDocument()
  })
})
