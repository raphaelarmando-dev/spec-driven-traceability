---
id: TASK-016
title: API e tela do grafo
status: todo
implements: [REQ-007]
covers: [REQ-007/AC-1, REQ-007/AC-2, REQ-007/AC-3]
depends_on: [TASK-012]
milestone: M1
---

## Objetivo

O app mostra o grafo numa tela nova, alimentada pela API `GET /api/graph`.

## Plano

1. Criar o endpoint `GET /api/graph`, usando o mesmo núcleo do comando `graph`.
2. Desenhar o grafo com React Flow (`@xyflow/react`, dependência nova, pedir aprovação), com os tokens visuais do REQ-002.
3. Painel de detalhes ao clicar num nó.

## Testes

- Teste de integração da API comparando com a saída do comando (AC-3).
- Testes de componente no Vitest: nós renderizados (AC-1) e painel de detalhes ao clicar (AC-2).

## Definição de pronto

- [ ] Merge na `main` com `Refs: TASK-016`.
