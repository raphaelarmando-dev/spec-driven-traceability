---
id: TASK-005
title: CI com build, testes e lint
status: todo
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

## Definição de pronto

- [ ] Run verde na `main`.
- [ ] Lint rodando localmente e no CI.
- [ ] Merge na `main` com `Refs: TASK-005`.
