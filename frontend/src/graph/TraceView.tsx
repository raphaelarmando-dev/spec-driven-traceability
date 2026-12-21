import { useEffect, useMemo, useState } from 'react'
import { useText } from '../i18n.ts'
import LanguageButton from '../LanguageButton.tsx'
import { editorLink, saveEditor, savedEditor, type Editor } from './editor.ts'
import { buildTree, summarize, type TreeEntry } from './tree.ts'
import type { GraphNode, TraceGraph } from './types.ts'

type Load =
  | { state: 'loading' }
  | { state: 'ready'; graph: TraceGraph }
  | { state: 'failed'; errors: string[] }

interface Props {
  onBack: () => void
}

// Tela de rastreabilidade: busca GET /api/graph e mostra uma árvore por requisito, como o "tree" do terminal
function TraceView({ onBack }: Props) {
  const t = useText()
  const [load, setLoad] = useState<Load>({ state: 'loading' })
  const [selected, setSelected] = useState<GraphNode | null>(null)
  // Itens abertos, pelo caminho na árvore: a mesma tarefa pode aparecer sob vários critérios
  const [open, setOpen] = useState<Set<string>>(new Set())
  // Erros das specs avisados ao vivo: o último grafo válido continua na tela (REQ-009)
  const [liveErrors, setLiveErrors] = useState<string[]>([])

  useEffect(() => {
    let active = true
    const refresh = () =>
      fetchGraph().then((result) => {
        if (!active) return
        setLoad(result)
        setLiveErrors([])
        // O item aberto no painel acompanha o grafo novo
        if (result.state === 'ready') {
          setSelected((current) => result.graph.nodes.find((node) => node.id === current?.id) ?? null)
        }
      })
    refresh()

    // Server-Sent Events: o servidor avisa quando uma spec, um teste ou a main mudam
    let events: EventSource | undefined
    if (typeof EventSource !== 'undefined') {
      events = new EventSource('/api/graph/events')
      events.addEventListener('graph', (event) => {
        const body = JSON.parse((event as MessageEvent<string>).data) as { errors?: string[] }
        if (body.errors) setLiveErrors(body.errors)
        else refresh()
      })
    }
    // Ignora a resposta se a tela fechou antes dela chegar
    return () => {
      active = false
      events?.close()
    }
  }, [])

  const tree = useMemo(() => (load.state === 'ready' ? buildTree(load.graph) : []), [load])

  const toggle = (path: string) =>
    setOpen((current) => {
      const next = new Set(current)
      if (next.has(path)) next.delete(path)
      else next.add(path)
      return next
    })

  return (
    <main className="terminal">
      <header className="terminal__bar">
        <button type="button" className="terminal__button" onClick={onBack}>
          {t('[esc] home')}
        </button>
        <h1 className="terminal__title">{t('Traceability')}</h1>
        <span className="terminal__ja" lang="ja" aria-hidden="true">
          追跡記録
        </span>
        <span className="stamp" lang="ja" aria-hidden="true">
          機密
        </span>
        <LanguageButton />
      </header>

      <section className="terminal__screen">
        <p className="terminal__prompt">
          &gt; noisy-boy graph .
          <span className="terminal__cursor" aria-hidden="true">
            █
          </span>
        </p>

        {load.state === 'loading' && <p className="terminal__dim">{t('reading specs, tests and git history…')}</p>}

        {load.state === 'failed' && (
          <div role="alert" className="terminal__errors">
            <p>{t('error: the graph could not be built')}</p>
            <ul>
              {load.errors.map((error) => (
                <li key={error}>{error}</li>
              ))}
            </ul>
          </div>
        )}

        {liveErrors.length > 0 && (
          <div role="status" className="terminal__errors">
            <p>{t('the specs have errors, showing the last valid graph')}</p>
            <ul>
              {liveErrors.map((error) => (
                <li key={error}>{error}</li>
              ))}
            </ul>
          </div>
        )}

        {load.state === 'ready' && (
          <>
            <SummaryLine graph={load.graph} />
            <ul className="tree" aria-label={t('Traceability tree')}>
              {tree.map((entry, index) => (
                <TreeLine
                  key={entry.node.id}
                  entry={entry}
                  path={entry.node.id}
                  prefix=""
                  last={index === tree.length - 1}
                  root
                  open={open}
                  onToggle={toggle}
                  onSelect={setSelected}
                  selected={selected}
                />
              ))}
            </ul>
          </>
        )}
      </section>

      {selected && load.state === 'ready' && (
        <Details node={selected} root={load.graph.root} onClose={() => setSelected(null)} />
      )}
    </main>
  )
}

function SummaryLine({ graph }: { graph: TraceGraph }) {
  const t = useText()
  const s = summarize(graph)
  return (
    <p className="terminal__dim">
      {`${s.requirements} ${t('requirements')} · ${s.tasks} ${t('tasks')} · ${s.tests} ${t('tests')} · ${s.files} ${t('files')} · ${s.covered}/${s.criteria} ${t('criteria covered')}`}
      {s.drifted > 0 && <span className="tree__alert"> · {s.drifted} {t('with drift')}</span>}
      {s.broken > 0 && <span className="tree__alert"> · {s.broken} {t('broken')}</span>}
    </p>
  )
}

interface LineProps {
  entry: TreeEntry
  path: string
  prefix: string
  last: boolean
  root?: boolean
  open: Set<string>
  onToggle: (path: string) => void
  onSelect: (node: GraphNode) => void
  selected: GraphNode | null
}

// Uma linha da árvore com os traços do "tree" (├─ └─ │) e, abaixo, os filhos quando aberta
function TreeLine({ entry, path, prefix, last, root, open, onToggle, onSelect, selected }: LineProps) {
  const { node, children } = entry
  const expanded = open.has(path)
  const branch = root ? '' : last ? '└─ ' : '├─ '
  const childPrefix = root ? '' : prefix + (last ? '   ' : '│  ')

  return (
    <li>
      <div className={`tree__line tree__line--${node.type}`}>
        <span className="tree__prefix" aria-hidden="true">
          {prefix}
          {branch}
        </span>
        {children.length > 0 ? (
          <button
            type="button"
            className="tree__toggle"
            aria-expanded={expanded}
            aria-label={`${expanded ? 'Collapse' : 'Expand'} ${node.id}`}
            onClick={() => onToggle(path)}
          >
            {expanded ? '[-]' : '[+]'}
          </button>
        ) : (
          <span className="tree__toggle" aria-hidden="true">
            {'   '}
          </span>
        )}
        <button
          type="button"
          className="tree__item"
          aria-pressed={selected?.id === node.id}
          onClick={() => onSelect(node)}
        >
          <Label node={node} />
        </button>
      </div>
      {expanded && (
        <ul className="tree">
          {children.map((child, index) => (
            <TreeLine
              key={child.node.id}
              entry={child}
              path={`${path}>${child.node.id}`}
              prefix={childPrefix}
              last={index === children.length - 1}
              open={open}
              onToggle={onToggle}
              onSelect={onSelect}
              selected={selected}
            />
          ))}
        </ul>
      )}
    </li>
  )
}

// Texto de cada tipo de item, em colunas curtas como num terminal
function Label({ node }: { node: GraphNode }) {
  const t = useText()
  switch (node.type) {
    case 'requirement':
      return (
        <>
          <strong>{node.id}</strong> <span className="tree__text">{node.title}</span> <span className="tree__status">[{node.status}]</span>
        </>
      )
    case 'criterion':
      return (
        <>
          <span className={node.covered ? 'tree__covered' : 'tree__missing'}>{node.covered ? '[x]' : '[ ]'}</span>{' '}
          {node.id.slice(node.id.indexOf('/') + 1)} <span className="tree__text">{node.text}</span>
          {node.proof && <ProofBadge node={node} />}
          {node.drift && <span className="tree__alert"> {t('[drift]')}</span>}
        </>
      )
    case 'task':
      return (
        <>
          <span className="tree__kind">task</span> {node.id} <span className="tree__text">{node.title}</span>{' '}
          <span className="tree__status">[{node.status}]</span>
          {node.drift && <span className="tree__alert"> {t('[drift]')}</span>}
        </>
      )
    case 'test':
      return (
        <>
          <span className="tree__kind">test</span> <span className="tree__text">{node.title}</span>
          {node.result && <span className="tree__status"> [{node.result.replace('_', ' ')}]</span>}
        </>
      )
    case 'file':
      return (
        <>
          <span className="tree__kind">file</span> {node.id}
        </>
      )
  }
}

// Coberto (tarefa done) sem prova é o destaque: uma promessa que nenhum teste confirma
function ProofBadge({ node }: { node: GraphNode }) {
  const t = useText()
  if (node.proof === 'proven') return <span className="tree__covered"> {t('[proven]')}</span>
  if (node.proof === 'broken') return <span className="tree__alert"> {t('[broken]')}</span>
  if (node.covered) return <span className="tree__alert"> {t('[promise without proof]')}</span>
  return <span className="tree__status"> {t('[unproven]')}</span>
}

function Details({ node, root, onClose }: { node: GraphNode; root?: string; onClose: () => void }) {
  const t = useText()
  const [editor, setEditor] = useState<Editor>(savedEditor)
  const link = editorLink(editor, root, node.file, node.line)
  const choose = (value: Editor) => {
    saveEditor(value)
    setEditor(value)
  }
  const rows: [string, string | undefined][] = [
    ['id', node.id],
    ['type', node.type],
    ['title', node.title],
    ['text', node.text],
    ['status', node.status],
    ['covered', node.covered === undefined ? undefined : node.covered ? 'yes' : 'no'],
    ['proof', node.proof],
    ['result', node.result],
    ['file', node.file],
  ]
  return (
    <aside className="details" aria-label={t('Item details')}>
      <div className="details__head">
        <span>{t('── details ──')}</span>
        <button type="button" className="terminal__button" onClick={onClose} aria-label={t('Close details')}>
          [x]
        </button>
      </div>
      <dl>
        {rows
          .filter(([, value]) => value !== undefined)
          .map(([name, value]) => (
            <div key={name} className="details__row">
              <dt>{name}</dt>
              <dd className={name === 'title' || name === 'text' ? 'details__text' : undefined}>{value}</dd>
            </div>
          ))}
      </dl>
      {link && (
        <p className="details__open">
          <a className="terminal__button" href={link}>
            {t('[ open in editor ]')}
          </a>
          <select aria-label="Editor" value={editor} onChange={(event) => choose(event.target.value as Editor)}>
            <option value="vscode">VS Code</option>
            <option value="idea">IntelliJ</option>
          </select>
        </p>
      )}
      {node.drift && (
        <section className="details__drift" aria-label={t('Commits after the spec')}>
          <p className="tree__alert">{t('changed after the spec')}</p>
          <ul>
            {node.drift.map((change) => (
              <li key={change.commit}>
                <p>
                  <strong>{change.commit}</strong> {change.date.slice(0, 10)} {change.author}
                </p>
                <p className="details__text">{change.message}</p>
                <p className="tree__status">{change.files.join(', ')}</p>
              </li>
            ))}
          </ul>
        </section>
      )}
    </aside>
  )
}

async function fetchGraph(): Promise<Load> {
  try {
    const response = await fetch('/api/graph')
    if (response.ok) {
      return { state: 'ready', graph: (await response.json()) as TraceGraph }
    }
    // 422: as specs têm erros, e a API lista quais são
    if (response.status === 422) {
      const body = (await response.json()) as { errors: string[] }
      return { state: 'failed', errors: body.errors }
    }
    return { state: 'failed', errors: [`the server answered ${response.status}`] }
  } catch {
    return { state: 'failed', errors: ['the server could not be reached'] }
  }
}

export default TraceView
