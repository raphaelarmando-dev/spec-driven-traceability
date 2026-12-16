---
id: TASK-023
title: Provar os critérios pelos relatórios de teste
status: done
implements: [REQ-012]
covers: [REQ-012/AC-1, REQ-012/AC-2, REQ-012/AC-3, REQ-012/AC-4]
depends_on: [TASK-022]
milestone: M2
---

## Objetivo

Separar o critério prometido (tarefa `done`) do provado (testes com o marcador rodaram e passaram).

## Plano

1. Ler o XML do Surefire/Failsafe e o `vitest-report.json`, com o XML protegido contra XXE.
2. Cada teste ganha `result`; cada critério ganha `proof`.
3. Relatório mais antigo que o commit do teste vira `stale`.
4. A árvore destaca a promessa sem prova.

## Testes

- Resultado por teste, critério provado, quebrado ou não provado, relatório antigo, XML com DTD recusado e destaque na tela.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-023`.
