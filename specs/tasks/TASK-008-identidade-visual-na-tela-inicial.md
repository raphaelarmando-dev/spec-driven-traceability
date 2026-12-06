---
id: TASK-008
title: Identidade visual na tela inicial
status: done
implements: [REQ-002]
covers: [REQ-002/AC-1, REQ-002/AC-2, REQ-002/AC-3, REQ-002/AC-4, REQ-002/AC-5]
depends_on: [TASK-003]
milestone: M0
---

## Objetivo

A tela inicial ganha a identidade visual do Noisy Boy, com a paleta em tokens CSS reutilizáveis pelas próximas telas.

## Plano

1. Definir os tokens de cor em `index.css`: marinho, violeta, amarelo LED, brasa e magenta.
2. Montar o fundo: gradiente, pinceladas violeta, retícula e linhas de varredura, tudo em CSS.
3. Criar a coluna vertical de kanji (仕様 追跡 検証, "especificação, rastreio, verificação") e o logotipo em texto com a fonte Audiowide em amarelo LED, com o katakana ノイジーボーイ embaixo. O emblema ficou para a TASK-009.
4. Fazer a cintilação do LED respeitar `prefers-reduced-motion`.

## Testes

- Contraste: um teste lê os tokens do CSS e calcula a razão de contraste do texto sobre o fundo (`[REQ-002/AC-1]`).
- Acessibilidade: o título acessível é "Noisy Boy" e os elementos japoneses têm `aria-hidden` (`[REQ-002/AC-2]`).
- Recursos externos: um teste procura recursos carregados de fora (`src`, `href`, `url()` e `@import` com `http(s)://`) no `index.html` e em todos os arquivos de `src/` (`[REQ-002/AC-5]`). A ausência de arte de terceiros é conferida na revisão do diff.
- Movimento reduzido: um teste lê o CSS e confirma que toda animação está dentro de `@media (prefers-reduced-motion: no-preference)` (`[REQ-002/AC-4]`).
- Verificação manual nas larguras de 360, 768 e 1920 px (AC-3; vira teste com Playwright mais adiante).

## Definição de pronto

- [x] Testes automatizados passando.
- [x] Verificação manual registrada.
- [x] Merge na `main` com `Refs: TASK-008`.

## Verificação manual (2026-12-05)

Feita no navegador do app, com o servidor de desenvolvimento:

| Largura × altura | Rolagem horizontal | Algo cortado ou sobreposto |
|---|---|---|
| 360 × 740 | não (largura do conteúdo = 360) | não |
| 768 × 1024 | não (768) | não |
| 1920 × 1080 | não (1920) | não |

A fonte Audiowide carregou do próprio app (`document.fonts.check` verdadeiro). O "reduzir movimento" não pôde ser ligado nesse navegador; o AC-4 fica coberto pelo teste automático.
