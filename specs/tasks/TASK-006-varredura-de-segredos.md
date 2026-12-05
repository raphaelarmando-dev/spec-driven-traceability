---
id: TASK-006
title: Varredura de segredos e atualização de dependências
status: todo
implements: [REQ-001]
covers: [REQ-001/AC-4]
depends_on: [TASK-005]
milestone: M0
---

## Objetivo

Impedir que segredos entrem no repositório e manter as dependências atualizadas automaticamente.

## Plano

1. Adicionar o gitleaks ao workflow de CI.
2. Ativar o secret scanning e a proteção de push no repositório (com autorização do mantenedor).
3. Criar `.github/dependabot.yml` para Maven, npm e GitHub Actions.

## Testes

- O gitleaks roda e fica verde no CI.
- Verificação manual registrada: um segredo falso numa branch descartável faz o gitleaks falhar.

## Definição de pronto

- [ ] Varredura verde na `main`.
- [ ] Dependabot configurado.
- [ ] Merge na `main` com `Refs: TASK-006`.
