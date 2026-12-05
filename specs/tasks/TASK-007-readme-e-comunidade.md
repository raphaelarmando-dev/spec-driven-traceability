---
id: TASK-007
title: README com selo do CI e arquivos da comunidade
status: todo
implements: [REQ-001]
covers: [REQ-001/AC-5]
depends_on: [TASK-005]
milestone: M0
---

## Objetivo

Quem abrir o repositório entende o que é a ferramenta, como rodar, como contribuir e vê o estado do CI.

## Plano

1. Escrever o README em inglês: o que é, estado atual, como compilar e rodar, e o selo do CI.
2. Escrever `CONTRIBUTING.md` (a parte pública das convenções) e `SECURITY.md`.
3. Fechar o M0: marcar as tarefas como `done`, o REQ-001 como `implemented` e atualizar os comandos no AGENTS.md.

## Testes

- O selo do CI aparece no README e aponta para o workflow da `main`.
- A suíte completa passa antes do fechamento do M0.

## Definição de pronto

- [ ] README, CONTRIBUTING e SECURITY publicados.
- [ ] REQ-001 com `status: implemented`.
- [ ] Merge na `main` com `Refs: TASK-007`.
