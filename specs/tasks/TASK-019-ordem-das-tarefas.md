---
id: TASK-019
title: Ordem das tarefas, ciclos e caminho crítico
status: doing
implements: [REQ-013]
covers: [REQ-013/AC-3, REQ-013/AC-4, REQ-013/AC-5]
depends_on: [TASK-012]
milestone: M2
---

## Objetivo

O Noisy Boy calcula em que ordem as tarefas podem ser feitas, recusa specs com dependência circular e mostra a cadeia de tarefas abertas que segura um marco.

## Plano

1. Pacote novo `plan`, em Java puro (sem Spring), com os algoritmos sobre o `SpecSet`. A busca de ciclos fica no pacote `spec`, junto da validação, para os dois pacotes não dependerem um do outro.
2. Ciclos: busca em profundidade com três estados (não visitado, em visita, visitado) sobre o `depends_on` das tarefas e dos requisitos. O `SpecReader` reporta cada ciclo como erro de leitura, com o caminho (`TASK-A -> TASK-B -> TASK-A`).
3. Ordem: algoritmo de Kahn (fila das tarefas sem dependência pendente). No empate, vence o menor ID, para a saída ser sempre a mesma.
4. Caminho crítico: entre as tarefas que não estão `done` de um marco, a maior cadeia de dependências, calculada percorrendo a ordem topológica e guardando, para cada tarefa, a cadeia mais longa que termina nela.
5. Comando novo `plan <pasta> [--milestone M2]`: imprime JSON versionado (`schemaVersion` 1) com `order` e `criticalPath`. Mesmos códigos de saída do `graph` (0, 1 e 2).

## Testes

- Ordem com dependências em diamante (A ← B, A ← C, B e C ← D): cada tarefa aparece depois das suas dependências, e o empate sai por ID (AC-3).
- Ciclo direto (A ↔ B) e ciclo longo (A → B → C → A): erro com o caminho completo; sem ciclo, nenhum erro (AC-4).
- Caminho crítico: tarefas `done` ficam de fora, só entra o marco pedido, e a maior cadeia vence (AC-5).
- Comando `plan` no próprio repositório: código 0 e JSON com as tarefas da pasta `specs/`.

## Fora de escopo

- Impacto de um requisito ou arquivo (AC-1 e AC-2): fica na TASK-020.
- Tela e API do plano.

## Definição de pronto

- [ ] Merge na `main` com `Refs: TASK-019`.
