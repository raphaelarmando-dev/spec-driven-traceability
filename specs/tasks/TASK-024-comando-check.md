---
id: TASK-024
title: Comando check para o CI
status: done
implements: [REQ-011, REQ-012]
covers: [REQ-011/AC-5, REQ-012/AC-5]
depends_on: [TASK-022, TASK-023]
milestone: M2
---

## Objetivo

Um comando que o CI roda para bloquear o merge quando há drift ou critério quebrado.

## Plano

1. `check <pasta>` lista cada item com drift (com os commits) e cada critério quebrado.
2. Saída 1 quando há algum; 0 quando está limpo; 2 para uso errado.
3. Promessa sem prova é contada, mas não bloqueia.

## Testes

- Drift lista os itens e sai com 1; critério quebrado sai com 1; repositório limpo sai com 0.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-024`.
