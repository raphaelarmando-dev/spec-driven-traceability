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

  it('[REQ-012/AC-3] shows how many criteria are proven and how many are broken', async () => {
    const proven = {
      ...graph,
      nodes: graph.nodes.map((node) =>
        node.id === 'REQ-001/AC-1'
          ? { ...node, proof: 'proven' as const }
          : node.id === 'REQ-001/AC-2'
            ? { ...node, proof: 'broken' as const }
            : node,
      ),
    }
    vi.stubGlobal('fetch', vi.fn(async () => new Response(JSON.stringify(proven))))
    render(<Home onOpenGraph={() => {}} />)

    const stats = await screen.findByLabelText('Repository status')
    expect(within(stats).getByText('proven').nextSibling).toHaveTextContent('1/2')
    expect(within(stats).getByText('broken').nextSibling).toHaveTextContent('1')
  })

  it('[REQ-011/AC-2] shows the tasks with drift, and hides the proof rows without test reports', async () => {
    const change = { commit: 'abc1234', date: '2026-01-02T10:00:00Z', author: 'Dev', message: 'm', files: ['a'] }
    const drifted = {
      ...graph,
      nodes: graph.nodes.map((node) => (node.type === 'task' ? { ...node, drift: [change] } : node)),
    }
    vi.stubGlobal('fetch', vi.fn(async () => new Response(JSON.stringify(drifted))))
    render(<Home onOpenGraph={() => {}} />)

    const stats = await screen.findByLabelText('Repository status')
    expect(within(stats).getByText('drift').nextSibling).toHaveTextContent('1')
    expect(within(stats).getByText('drift').parentElement).toHaveClass('hud__alert')
    expect(within(stats).queryByText('proven')).not.toBeInTheDocument()
  })

  it('[REQ-007/AC-1] still works when the API is not available', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => new Response('', { status: 500 })))
    render(<Home onOpenGraph={() => {}} />)

    expect(await screen.findByText('repository offline')).toBeInTheDocument()
    expect(screen.getByRole('heading', { level: 1, name: 'Noisy Boy' })).toBeInTheDocument()
  })
})
