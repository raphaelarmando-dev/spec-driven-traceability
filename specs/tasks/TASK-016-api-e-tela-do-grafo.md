---
id: TASK-016
title: API e tela de rastreabilidade
status: doing
implements: [REQ-007]
covers: [REQ-007/AC-1, REQ-007/AC-2, REQ-007/AC-3]
depends_on: [TASK-012]
milestone: M1
---

## Objetivo

O app mostra a rastreabilidade numa árvore por requisito, alimentada pela API `GET /api/graph`.

## Plano

1. Criar o endpoint `GET /api/graph`, usando o mesmo núcleo do comando `graph`.
2. Montar a árvore no frontend a partir do JSON (requisito → critério → tarefa, teste, arquivo), no estilo de terminal do REQ-002, sem dependência nova.
3. Painel de detalhes ao clicar num item.

## Testes

- Teste de integração da API comparando com a saída do comando (AC-3).
- Testes de componente no Vitest: árvore com requisitos, critérios e ligações (AC-1) e painel de detalhes ao clicar (AC-2).

## Definição de pronto

- [ ] Merge na `main` com `Refs: TASK-016`.
