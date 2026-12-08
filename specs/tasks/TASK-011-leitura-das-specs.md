---
id: TASK-011
title: Leitura do front matter e dos critérios
status: todo
implements: [REQ-003]
covers: [REQ-003/AC-1, REQ-003/AC-2, REQ-003/AC-3, REQ-003/AC-4]
depends_on: []
milestone: M1
---

## Objetivo

O núcleo em Java puro (sem Spring) lê as specs de uma pasta e devolve requisitos, tarefas, critérios e a lista de erros.

## Plano

1. Criar o pacote `spec` com o modelo (requisito, tarefa, critério, erro de leitura).
2. Ler o front matter com SnakeYAML (já vem com o Spring Boot) e validar campos e status.
3. Ler os critérios `AC-n` do corpo com commonmark-java (dependência nova, pedir aprovação).
4. Validar as referências entre IDs e juntar todos os erros, sem parar no primeiro.

## Testes

- Testes unitários com pastas de exemplo em `src/test/resources`: specs válidas, front matter quebrado, status desconhecido, ID inexistente.
- Um teste que lê o `specs/` do próprio repositório e espera zero erros (AC-4).

## Definição de pronto

- [ ] Critérios do REQ-003 com testes marcados.
- [ ] Merge na `main` com `Refs: TASK-011`.
