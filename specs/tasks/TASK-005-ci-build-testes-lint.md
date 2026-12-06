---
id: TASK-005
title: CI com build, testes e lint
status: done
implements: [REQ-001]
covers: [REQ-001/AC-4]
depends_on: [TASK-004]
milestone: M0
---

## Objetivo

A cada push, em qualquer branch, o GitHub Actions compila, testa e roda o lint do backend e do frontend.

## Plano

1. Criar o repositório no GitHub (com autorização do mantenedor) e fazer o primeiro push.
2. Criar `.github/workflows/ci.yml` com build e testes.
3. Adicionar o lint: ESLint no frontend e Spotless no backend, local e no CI.

## Testes

- O próprio workflow: o run fica verde na aba Actions.
- O lint falha de propósito com um arquivo mal formatado e volta a passar depois da correção (verificação manual registrada).

## Verificação manual do lint (2026-12-06)

- Branch descartável com um `import` sem uso em `StatusResponse.java` e um arquivo `.ts` com `debugger` e variável sem uso, commitada com `--no-verify`.
- O CI ficou vermelho: o Spotless acusou o formato do `StatusResponse.java` e o build parou na fase `validate`.
- Depois do `git revert`, o CI voltou a ficar verde.
- A branch foi apagada, local e remota. O oxlint não apareceu no run vermelho, porque o Spotless para o build antes dele; o oxlint foi provado localmente (saída com código 1).

## Definição de pronto

- [x] Run verde na `main` (conferir depois do merge, na aba Actions).
- [x] Lint rodando localmente e no CI.
- [x] Merge na `main` com `Refs: TASK-005`.
