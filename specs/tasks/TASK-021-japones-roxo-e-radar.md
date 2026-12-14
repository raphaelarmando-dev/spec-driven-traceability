---
id: TASK-021
title: Japonês em LED, roxo e radar em sincronia
status: done
implements: [REQ-002]
covers: [REQ-002/AC-1, REQ-002/AC-2, REQ-002/AC-4]
depends_on: [TASK-017]
milestone: M1
---

## Objetivo

O HUD ganha mais elementos em japonês (amarelo LED) e detalhes em roxo, sem perder a cara de terminal de agência ou hacker, e o radar passa a acender cada ponto quando o ponteiro passa por ele.

## Plano

1. Palavras japonesas genéricas (vigilância, rastreio, especificação, verificação) na coluna vertical, na prancha, no rodapé e no topo da árvore, mais o selo 機密 (confidencial).
2. Token roxo para molduras, linhas e destaques.
3. Radar: a duração e o atraso de cada ponto são calculados pelo ângulo dele, em sincronia com o ponteiro.

## Testes

- O roxo entra no teste de contraste (AC-1).
- Todo elemento em japonês é escondido do leitor de tela, na home e na árvore (AC-2).
- Cada ponto do radar acende no instante em que o feixe chega ao ângulo dele; a animação só existe fora do "reduzir movimento" (AC-4).

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-021`.
