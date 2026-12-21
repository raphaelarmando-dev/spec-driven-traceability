---
id: TASK-033
title: Home com prova e drift
status: done
implements: [REQ-011, REQ-012]
covers: [REQ-011/AC-2, REQ-012/AC-3]
depends_on: [TASK-032]
milestone: M2
---

## Objetivo

A tela inicial mostra, junto dos números do repositório, quantos critérios estão provados ou quebrados e quantas tarefas têm drift.

## Plano

1. O resumo do grafo conta critérios provados e quebrados e tarefas com drift.
2. A home mostra as linhas novas; drift e quebrados em cor de alerta; as linhas de prova só aparecem se há relatórios de teste.

## Testes

- Provados e quebrados aparecem; drift aparece em alerta; sem relatórios, não há linha de prova.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-033`.
