---
id: TASK-030
title: Drift sem o ruído dos arquivos compartilhados
status: done
implements: [REQ-011]
covers: [REQ-011/AC-6, REQ-011/AC-7]
depends_on: [TASK-022]
milestone: M2
---

## Objetivo

Neste repositório o drift acusava dezenas de itens, porque cada tarefa nova mexe em arquivos de tarefas antigas. Dois ajustes: arquivos de build e configuração deixam de contar, e commits que entregam outra tarefa (mexem em alguma spec) também.

## Plano

1. Uma classe `CodeFiles` decide o que conta como código de uma tarefa.
2. O leitor do grafo passa a usá-la.
3. O `DriftReader` ignora commits que mudam qualquer arquivo em `specs/`.

## Testes

- Código-fonte conta; build, configuração, specs e documentação não.
- Commit que entrega outra tarefa não é drift; edição solta depois dele é.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-030`.
