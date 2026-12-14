import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import App from './App'
import { contrastRatio, readColorTokens } from './test/contrast'
import indexCss from './index.css?raw'
import indexHtml from '../index.html?raw'

// Todos os arquivos do app, como texto (os testes e seus auxiliares ficam de fora)
const sourceFiles = import.meta.glob<string>(['./**/*', '!./**/*.test.*', '!./test/**'], {
  query: '?raw',
  import: 'default',
  eager: true,
})

const japanese = /[぀-ヿ一-鿿]/

describe('REQ-002 visual identity', () => {
  it('[REQ-002/AC-1] terminal text has at least 4.5:1 contrast on the terminal backgrounds', () => {
    const tokens = readColorTokens(indexCss)

    for (const text of ['--term-fg', '--term-fg-dim', '--term-accent', '--term-warn', '--term-led', '--term-purple']) {
      for (const background of ['--term-bg', '--term-panel']) {
        const ratio = contrastRatio(tokens[text], tokens[background])
        expect(ratio, `${text} on ${background}`).toBeGreaterThanOrEqual(4.5)
      }
    }
  })

  it('[REQ-002/AC-2] screen readers get the title "Noisy Boy" and skip the Japanese text', () => {
    const { container } = render(<App />)

    expect(screen.getByRole('heading', { level: 1, name: 'Noisy Boy' })).toBeInTheDocument()

    const decorative = container.querySelectorAll('[lang="ja"]')
    expect(decorative.length).toBeGreaterThan(0)
    decorative.forEach((element) => expect(element).toHaveAttribute('aria-hidden', 'true'))

    // Nenhum texto japonês pode ficar fora de um elemento escondido do leitor de tela
    const walker = document.createTreeWalker(container, NodeFilter.SHOW_TEXT)
    for (let node = walker.nextNode(); node; node = walker.nextNode()) {
      if (japanese.test(node.textContent ?? '')) {
        expect(node.parentElement?.closest('[aria-hidden="true"]')).not.toBeNull()
      }
    }
  })

  it('[REQ-002/AC-2] the HUD decorations are hidden from screen readers', () => {
    const { container } = render(<App />)

    for (const selector of ['svg.blueprint', 'svg.radar', '.hud__stream', '.hud__top', '.hud__slot', '.hud__kanji', '.hud__foot']) {
      expect(container.querySelector(selector), selector).toHaveAttribute('aria-hidden', 'true')
    }
    expect(screen.getByRole('button', { name: 'Graph' })).toBeInTheDocument()
  })

  it('[REQ-002/AC-4] animations exist only inside the prefers-reduced-motion: no-preference block', () => {
    const marker = '@media (prefers-reduced-motion: no-preference)'
    const start = indexCss.indexOf(marker)
    expect(start).toBeGreaterThanOrEqual(0)

    // Recorta o bloco contando as chaves até fechar a do @media
    let depth = 0
    let end = indexCss.indexOf('{', start)
    do {
      if (indexCss[end] === '{') depth++
      if (indexCss[end] === '}') depth--
      end++
    } while (depth > 0 && end < indexCss.length)

    const inside = indexCss.slice(start, end)
    const outside = indexCss.slice(0, start) + indexCss.slice(end)

    expect(inside).toMatch(/animation\s*:/)
    expect(outside).not.toMatch(/\b(animation|transition)\s*:/)
  })

  it('[REQ-002/AC-5] nothing is loaded from external servers', () => {
    const files: Record<string, string> = {
      'index.html': indexHtml,
      ...sourceFiles,
    }
    const external = [
      /\b(src|href)\s*=\s*["']?(https?:)?\/\//i,
      /url\(\s*["']?(https?:)?\/\//i,
      /@import\s+(url\()?\s*["']?(https?:)?\/\//i,
    ]

    expect(Object.keys(sourceFiles)).toContain('./App.tsx')
    for (const [name, content] of Object.entries(files)) {
      for (const pattern of external) {
        expect(content, `${name} matches ${pattern}`).not.toMatch(pattern)
      }
    }
  })
})
