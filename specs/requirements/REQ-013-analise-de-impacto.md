---
id: REQ-013
title: Análise de impacto e ordem das tarefas
type: functional
status: implemented
priority: should
milestone: M2
depends_on: [REQ-004, REQ-006]
---

## Contexto

Antes de mudar uma spec ou um arquivo, é preciso saber o que mais será afetado. E, com várias tarefas dependendo umas das outras, é preciso saber em que ordem dá para trabalhar e qual cadeia de tarefas atrasa o marco inteiro. As duas perguntas são buscas no grafo.

## Requisito

Como mantenedor ou orquestrador, quero saber o que é afetado por uma mudança e em que ordem as tarefas podem ser feitas.

## Critérios de aceite

- **AC-1:** Dado um requisito, quando eu peço o impacto dele, então recebo os critérios, as tarefas, os testes e os arquivos ligados a ele, direta ou indiretamente, com o caminho que liga cada um.
- **AC-2:** Dado um arquivo, quando eu peço o impacto dele, então recebo as tarefas que o mudaram e os requisitos e critérios em risco.
- **AC-3:** Dadas as tarefas e o `depends_on` delas, quando a ordem é calculada, então cada tarefa aparece depois de todas as suas dependências (ordem topológica).
- **AC-4:** Dado um ciclo em `depends_on` (A depende de B, que depende de A), quando as specs são lidas, então o ciclo é reportado como erro, com as tarefas envolvidas.
- **AC-5:** Dadas as tarefas abertas de um marco, quando eu peço o caminho crítico, então recebo a maior cadeia de dependências ainda não concluída.

## Fora de escopo

- Estimar tempo ou esforço das tarefas.
