---
id: TASK-017
title: Visual de terminal azul
status: todo
implements: [REQ-002]
covers: [REQ-002/AC-1, REQ-002/AC-2, REQ-002/AC-3, REQ-002/AC-4, REQ-002/AC-5]
depends_on: [TASK-016]
milestone: M1
---

## Objetivo

O app inteiro passa para o visual de terminal azul do REQ-002, começando pela tela inicial.

## Plano

1. Trocar os tokens de cor pelos do terminal e aplicar na tela inicial (sem kanji e sem pinceladas).
2. Remover a fonte Audiowide (`@fontsource/audiowide`) e usar a monoespaçada do sistema.
3. Gerar a nova imagem de capa do README a partir do jar.

## Testes

- Os testes de `VisualIdentity.test.tsx` passam a valer para os tokens novos (AC-1 a AC-5).

## Definição de pronto

- [ ] Merge na `main` com `Refs: TASK-017`.
