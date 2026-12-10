---
id: TASK-015
title: Ligação das tarefas com os arquivos pelo git
status: done
implements: [REQ-006]
covers: [REQ-006/AC-1, REQ-006/AC-2]
depends_on: [TASK-012]
milestone: M1
---

## Objetivo

O grafo ganha nós de arquivo, ligados às tarefas pelos commits da `main` com `Refs: TASK-xxx`.

## Plano

1. Ler o histórico da `main` com JGit (dependência nova, pedir aprovação).
2. Extrair o rodapé `Refs:` e os arquivos alterados de cada commit.
3. Criar nós `file` e arestas `changed`.

## Testes

- Teste com um repositório git temporário criado no próprio teste: commits com e sem `Refs:` (AC-1, AC-2).

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-015`.
