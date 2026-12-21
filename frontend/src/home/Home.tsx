import { useEffect, useState } from 'react'
import { summarize, type Summary } from '../graph/tree.ts'
import type { TraceGraph } from '../graph/types.ts'
import { useText } from '../i18n.ts'
import LanguageButton from '../LanguageButton.tsx'
import Blueprint from './Blueprint.tsx'
import Radar from './Radar.tsx'

interface Props {
  onOpenGraph: () => void
}

// Coluna de dados rolando, só de enfeite (repetida para o rolamento não ter emenda)
const stream = Array.from({ length: 24 }, (_, i) => {
  const address = (0xa000 + i * 0x2f).toString(16).toUpperCase()
  const ids = ['REQ', 'TASK', 'TEST', 'FILE']
  return `0x${address}  ${ids[i % 4]}-${String((i * 7) % 20).padStart(3, '0')}  ${i % 5 === 0 ? 'WARN' : 'OK'}`
})

// Tela inicial em estilo HUD: prancha técnica no centro e os números reais do repositório ao lado
function Home({ onOpenGraph }: Props) {
  const summary = useSummary()
  const t = useText()

  return (
    <main className="terminal hud">
      <div className="hud__frame">
        {/* Fora do cabeçalho: ele é enfeite e fica escondido do leitor de tela */}
        <div className="hud__language">
          <LanguageButton />
        </div>

        <header className="hud__top" aria-hidden="true">
          <span>SYS // NOISY-BOY</span>
          <span className="stamp" lang="ja" aria-hidden="true">
            機密
          </span>
          <span className="hud__ticks" />
          <span>NODE 127.0.0.1</span>
        </header>

        <div className="hud__grid">
          <div className="hud__stream" aria-hidden="true">
            <pre>{[...stream, ...stream].join('\n')}</pre>
          </div>

          {/* Vigilância, rastreio, verificação */}
          <p className="hud__kanji" lang="ja" aria-hidden="true">
            <span>監視追跡</span>
            <span>仕様検証</span>
          </p>

          <section className="hud__core">
            <Blueprint />
          </section>

          <aside className="hud__side">
            <Radar />
            <h1 className="wordmark">Noisy Boy</h1>
            <p className="katakana" lang="ja" aria-hidden="true">
              ノイジーボーイ
            </p>
            <p className="tagline">{t('Spec-driven traceability')}</p>

            <Stats summary={summary} />

            <button type="button" className="led-button" onClick={onOpenGraph}>
              <span aria-hidden="true">[ </span>
              {t('Graph')}
              <span aria-hidden="true"> ]</span>
            </button>

            {/* Espaço reservado para a figura, até existir um desenho autoral */}
            <div className="hud__slot" aria-hidden="true">
              <span>UNIT-01</span>
              <span>DESIGN PENDING</span>
            </div>
          </aside>
        </div>

        <footer className="hud__foot" aria-hidden="true">
          <span>CLASSIFIED // LOCAL ACCESS ONLY</span>
          <span lang="ja" aria-hidden="true">
            接続中 · 解析中 · 照合中
          </span>
        </footer>
      </div>
    </main>
  )
}

function Stats({ summary }: { summary: Summary | 'offline' | undefined }) {
  const t = useText()
  if (summary === undefined) {
    return <p className="hud__status">{t('scanning repository…')}</p>
  }
  if (summary === 'offline') {
    return <p className="hud__status">{t('repository offline')}</p>
  }
  const percent = summary.criteria === 0 ? 0 : Math.round((summary.covered / summary.criteria) * 100)
  const filled = Math.round(percent / 10)
  return (
    <dl className="hud__stats" aria-label={t('Repository status')}>
      <div>
        <dt>{t('requirements')}</dt>
        <dd>{summary.requirements}</dd>
      </div>
      <div>
        <dt>{t('tasks')}</dt>
        <dd>{summary.tasks}</dd>
      </div>
      <div>
        <dt>{t('tests')}</dt>
        <dd>{summary.tests}</dd>
      </div>
      <div>
        <dt>{t('files')}</dt>
        <dd>{summary.files}</dd>
      </div>
      {summary.hasProof && (
        <div>
          <dt>{t('proven')}</dt>
          <dd>
            {summary.proven}/{summary.criteria}
          </dd>
        </div>
      )}
      {summary.hasProof && summary.broken > 0 && (
        <div className="hud__alert">
          <dt>{t('broken')}</dt>
          <dd>{summary.broken}</dd>
        </div>
      )}
      <div className={summary.drifted > 0 ? 'hud__alert' : undefined}>
        <dt>{t('drift')}</dt>
        <dd>{summary.drifted}</dd>
      </div>
      <div className="hud__coverage">
        <dt>{t('coverage')}</dt>
        <dd>
          <span aria-hidden="true">{'█'.repeat(filled) + '░'.repeat(10 - filled)} </span>
          {summary.covered}/{summary.criteria} {t('criteria')} ({percent}%)
        </dd>
      </div>
    </dl>
  )
}

// Busca o grafo uma vez e guarda só o resumo; sem API, a home continua funcionando
function useSummary() {
  const [summary, setSummary] = useState<Summary | 'offline'>()

  useEffect(() => {
    let active = true
    fetch('/api/graph')
      .then(async (response) => {
        if (!response.ok) throw new Error(String(response.status))
        const graph = (await response.json()) as TraceGraph
        if (active) setSummary(summarize(graph))
      })
      .catch(() => {
        if (active) setSummary('offline')
      })
    return () => {
      active = false
    }
  }, [])

  return summary
}

export default Home
