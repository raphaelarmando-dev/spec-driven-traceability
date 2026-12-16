---
id: TASK-025
title: Comando init e critérios em inglês
status: done
implements: [REQ-015]
covers: [REQ-015/AC-1, REQ-015/AC-2, REQ-015/AC-3]
depends_on: [TASK-024]
milestone: M2
---

## Objetivo

Começar a usar a ferramenta num projeto qualquer com um comando.

## Plano

1. `init <pasta>` cria um requisito e uma tarefa de exemplo, sem sobrescrever nada.
2. O leitor aceita `## Acceptance criteria`.

## Testes

- Specs criadas são lidas sem erros; pasta com `specs/` fica como está.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-025`.
