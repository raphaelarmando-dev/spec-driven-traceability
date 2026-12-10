---
id: REQ-006
title: Ligação das tarefas com o código pelo histórico do git
type: functional
status: implemented
priority: should
milestone: M1
depends_on: [REQ-004]
---

## Contexto

Cada tarefa entra na `main` como um commit com o rodapé `Refs: TASK-xxx`. Os arquivos alterados por esse commit pertencem à tarefa. Essa ligação é a base do aviso de drift do M2.

## Requisito

Como mantenedor, quero ver no grafo quais arquivos de código cada tarefa alterou, para saber o que olhar quando uma spec muda.

## Critérios de aceite

- **AC-1:** Dados os commits da `main` com o rodapé `Refs: TASK-xxx`, quando o grafo é montado, então existe uma aresta da tarefa para cada arquivo alterado por esses commits.
- **AC-2:** Dado um commit sem `Refs:` ou com uma tarefa inexistente, quando o grafo é montado, então ele é ignorado ou reportado, sem interromper a montagem.

## Fora de escopo

- Detectar o drift (M2).
- Ler branches além da `main`.
