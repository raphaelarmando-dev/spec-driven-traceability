---
id: TASK-004
title: Hooks locais de pre-commit e pre-push
status: todo
implements: [REQ-001]
covers: [REQ-001/AC-3]
depends_on: [TASK-003]
milestone: M0
---

## Objetivo

Tornar difícil fazer commit ou push de código quebrado na máquina local.

## Plano

1. Criar `.githooks/pre-commit`, que roda os testes unitários.
2. Criar `.githooks/pre-push`, que roda a suíte completa.
3. Documentar a ativação (`git config core.hooksPath .githooks`) no AGENTS.md.

## Testes

- Verificação manual registrada nesta tarefa: com um teste quebrado de propósito, o commit é bloqueado e a saída mostra o teste que falhou. Depois, o teste é restaurado.

## Definição de pronto

- [ ] Hooks funcionando no Git Bash e no PowerShell (Git for Windows).
- [ ] Verificação manual registrada.
- [ ] Merge na `main` com `Refs: TASK-004`.
