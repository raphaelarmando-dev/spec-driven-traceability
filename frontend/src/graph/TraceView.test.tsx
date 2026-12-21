import { act, fireEvent, render, screen, within } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import TraceView from './TraceView.tsx'
import type { TraceGraph } from './types.ts'

const graph: TraceGraph = {
  schemaVersion: 1,
  nodes: [
    {
      id: 'REQ-001',
      type: 'requirement',
      title: 'Read the specs',
      status: 'approved',
      file: 'specs/requirements/REQ-001-x.md',
    },
    { id: 'REQ-001/AC-1', type: 'criterion', text: 'Given specs, then a graph', covered: true },
    { id: 'REQ-001/AC-2', type: 'criterion', text: 'Given errors, then a list', covered: false },
    { id: 'TASK-001', type: 'task', title: 'Reader', status: 'done', file: 'specs/tasks/TASK-001-x.md' },
    { id: 'src/ReaderTest.java#reads', type: 'test', title: 'reads', file: 'src/ReaderTest.java' },
    { id: 'src/Reader.java', type: 'file', file: 'src/Reader.java' },
  ],
  edges: [
    { from: 'REQ-001', to: 'REQ-001/AC-1', type: 'has_criterion' },
    { from: 'REQ-001', to: 'REQ-001/AC-2', type: 'has_criterion' },
    { from: 'REQ-001/AC-1', to: 'src/ReaderTest.java#reads', type: 'tested_by' },
    { from: 'TASK-001', to: 'REQ-001/AC-1', type: 'covers' },
    { from: 'TASK-001', to: 'src/Reader.java', type: 'changed' },
  ],
}

function answer(status: number, body: unknown) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async () => new Response(JSON.stringify(body), { status })),
  )
}

const expand = (id: string) => fireEvent.click(screen.getByRole('button', { name: `Expand ${id}` }))

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('TraceView', () => {
  it('[REQ-007/AC-1] shows each requirement with its criteria, coverage, tasks, tests and files', async () => {
    answer(200, graph)
    render(<TraceView onBack={() => {}} />)

    await screen.findByText('1 requirements · 1 tasks · 1 tests · 1 files · 1/2 criteria covered')
    expand('REQ-001')
    expand('REQ-001/AC-1')
    expand('TASK-001')

    const tree = screen.getByRole('list', { name: 'Traceability tree' })
    expect(within(tree).getByText('[x]')).toBeInTheDocument()
    expect(within(tree).getByText('[ ]')).toBeInTheDocument()
    expect(within(tree).getByRole('button', { name: /TASK-001 Reader/ })).toBeInTheDocument()
    expect(within(tree).getByRole('button', { name: 'test reads' })).toBeInTheDocument()
    expect(within(tree).getByRole('button', { name: 'file src/Reader.java' })).toBeInTheDocument()
    expect(fetch).toHaveBeenCalledWith('/api/graph')
  })

  it('[REQ-002/AC-1] written text uses the LED style and the IDs do not', async () => {
    answer(200, graph)
    render(<TraceView onBack={() => {}} />)

    await screen.findByText('Read the specs')
    expand('REQ-001')

    expect(screen.getByText('Read the specs')).toHaveClass('tree__text')
    expect(screen.getByText('Given specs, then a graph')).toHaveClass('tree__text')
    expect(screen.getByText('REQ-001')).not.toHaveClass('tree__text')
  })

  it('[REQ-012/AC-3] a covered criterion without proof is highlighted', async () => {
    const nodes = graph.nodes.map((node) =>
      node.type === 'criterion' ? { ...node, proof: 'unproven' as const } : node,
    )
    answer(200, { ...graph, nodes })
    render(<TraceView onBack={() => {}} />)

    await screen.findByText('Read the specs')
    expand('REQ-001')

    // Só o AC-1 é coberto: o AC-2 fica como não provado, sem alarme
    expect(screen.getByText('[promise without proof]')).toHaveClass('tree__alert')
    expect(screen.getByText('[unproven]')).toBeInTheDocument()
  })

  it('[REQ-008/AC-3] remembers the chosen editor', async () => {
    answer(200, { ...graph, root: '/repo' })
    const first = render(<TraceView onBack={() => {}} />)
    fireEvent.click(await screen.findByRole('button', { name: /REQ-001 Read the specs/ }))
    fireEvent.change(screen.getByRole('combobox', { name: 'Editor' }), { target: { value: 'idea' } })
    first.unmount()

    render(<TraceView onBack={() => {}} />)
    fireEvent.click(await screen.findByRole('button', { name: /REQ-001 Read the specs/ }))

    expect(screen.getByRole('link', { name: '[ open in editor ]' })).toHaveAttribute(
      'href',
      'idea://open?file=/repo/specs/requirements/REQ-001-x.md',
    )
    localStorage.clear()
  })

  it('[REQ-011/AC-2] shows the commits that caused the drift', async () => {
    const change = { commit: 'abc1234', date: '2026-01-02T10:00:00Z', author: 'Dev', message: 'change it', files: ['src/Reader.java'] }
    const nodes = graph.nodes.map((node) => (node.type === 'task' ? { ...node, drift: [change] } : node))
    answer(200, { ...graph, nodes })
    render(<TraceView onBack={() => {}} />)

    await screen.findByText(/1 with drift/)
    expand('REQ-001')
    expand('REQ-001/AC-1')
    fireEvent.click(screen.getByRole('button', { name: /TASK-001 Reader/ }))

    const commits = screen.getByRole('region', { name: 'Commits after the spec' })
    expect(within(commits).getByText('abc1234')).toBeInTheDocument()
    expect(within(commits).getByText('change it')).toBeInTheDocument()
    expect(within(commits).getByText('src/Reader.java')).toBeInTheDocument()
  })

  describe('live updates', () => {
    class FakeEventSource {
      static last: FakeEventSource
      listeners = new Map<string, (event: MessageEvent<string>) => void>()
      closed = false
      url: string
      constructor(url: string) {
        this.url = url
        FakeEventSource.last = this
      }
      addEventListener(name: string, listener: (event: MessageEvent<string>) => void) {
        this.listeners.set(name, listener)
      }
      close() {
        this.closed = true
      }
      emit(data: unknown) {
        this.listeners.get('graph')?.({ data: JSON.stringify(data) } as MessageEvent<string>)
      }
    }

    afterEach(() => {
      vi.unstubAllGlobals()
    })

    it('[REQ-009/AC-1] shows the new graph when the server reports a change, without reloading', async () => {
      const renamed = {
        ...graph,
        nodes: graph.nodes.map((node) => (node.id === 'REQ-001' ? { ...node, title: 'Renamed spec' } : node)),
      }
      const responses = [graph, renamed]
      vi.stubGlobal('EventSource', FakeEventSource)
      vi.stubGlobal(
        'fetch',
        vi.fn(async () => new Response(JSON.stringify(responses.shift() ?? renamed))),
      )
      render(<TraceView onBack={() => {}} />)
      await screen.findByText('Read the specs')

      act(() => FakeEventSource.last.emit({ schemaVersion: 1, changed: ['REQ-001'] }))

      expect(await screen.findByText('Renamed spec')).toBeInTheDocument()
      expect(FakeEventSource.last.url).toBe('/api/graph/events')
    })

    it('[REQ-009/AC-4] keeps the last valid graph and shows the errors of a broken spec', async () => {
      vi.stubGlobal('EventSource', FakeEventSource)
      answer(200, graph)
      render(<TraceView onBack={() => {}} />)
      await screen.findByText('Read the specs')

      act(() => FakeEventSource.last.emit({ schemaVersion: 1, errors: ['specs/x.md: broken'] }))

      expect(await screen.findByText('specs/x.md: broken')).toBeInTheDocument()
      expect(screen.getByText('Read the specs')).toBeInTheDocument()
    })

    it('[REQ-009/AC-1] stops listening when the screen closes', async () => {
      vi.stubGlobal('EventSource', FakeEventSource)
      answer(200, graph)
      const view = render(<TraceView onBack={() => {}} />)
      await screen.findByText('Read the specs')

      view.unmount()

      expect(FakeEventSource.last.closed).toBe(true)
    })
  })

  it('[REQ-002/AC-2] the Japanese decorations are hidden from screen readers', async () => {
    answer(200, graph)
    const { container } = render(<TraceView onBack={() => {}} />)

    await screen.findByText('Read the specs')
    const japanese = container.querySelectorAll('[lang="ja"]')

    expect(japanese.length).toBeGreaterThan(0)
    japanese.forEach((element) => expect(element).toHaveAttribute('aria-hidden', 'true'))
  })

  it('[REQ-007/AC-2] shows the id, title, status and file of the clicked item', async () => {
    answer(200, graph)
    render(<TraceView onBack={() => {}} />)

    fireEvent.click(await screen.findByRole('button', { name: /REQ-001 Read the specs/ }))

    const details = screen.getByRole('complementary', { name: 'Item details' })
    expect(within(details).getByText('REQ-001')).toBeInTheDocument()
    expect(within(details).getByText('Read the specs')).toBeInTheDocument()
    expect(within(details).getByText('approved')).toBeInTheDocument()
    expect(within(details).getByText('specs/requirements/REQ-001-x.md')).toBeInTheDocument()
  })

  it('[REQ-007/AC-1] lists the spec errors when the graph cannot be built', async () => {
    answer(422, { errors: ['specs/tasks/TASK-001-x.md: unknown status'] })

    render(<TraceView onBack={() => {}} />)

    expect(await screen.findByRole('alert')).toHaveTextContent('specs/tasks/TASK-001-x.md: unknown status')
  })
})
