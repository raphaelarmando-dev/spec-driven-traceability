---
id: TASK-006
title: Varredura de segredos e atualização de dependências
status: done
implements: [REQ-001]
covers: [REQ-001/AC-4]
depends_on: [TASK-005]
milestone: M0
---

## Objetivo

Impedir que segredos entrem no repositório e manter as dependências atualizadas automaticamente.

## Plano

1. Adicionar o gitleaks ao workflow de CI.
2. Ativar o secret scanning e a proteção de push no repositório (com autorização do mantenedor). Em 2026-12-06 os dois já estavam ativos: repositórios públicos novos vêm com eles ligados. Só conferir pela API.
3. Criar `.github/dependabot.yml` para Maven, npm e GitHub Actions.

## Testes

- O gitleaks roda e fica verde no CI.
- Verificação manual registrada: um segredo falso numa branch descartável faz o gitleaks falhar.

## Verificação manual da varredura (2026-12-06)

- Branch descartável com um arquivo contendo um token falso no formato de um token pessoal do GitHub, gerado ao acaso na hora (não vale em serviço nenhum). Commit e push com `--no-verify`.
- A push protection do GitHub deixou passar, porque o token é falso e não passa na checagem de validade dela.
- O CI ficou vermelho no passo do gitleaks: `RuleID: github-pat`, `leaks found: 1`. Os passos de build e testes foram pulados.
- A branch foi apagada, local e remota.
- O run da branch da tarefa, sem o segredo falso, ficou verde com "No leaks detected".

## Definição de pronto

- [x] Varredura verde na `main` (conferir depois do merge, na aba Actions).
- [x] Dependabot configurado.
- [x] Merge na `main` com `Refs: TASK-006`.
