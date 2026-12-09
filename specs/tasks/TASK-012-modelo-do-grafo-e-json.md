---
id: TASK-012
title: Modelo do grafo e saída em JSON
status: doing
implements: [REQ-004]
covers: [REQ-004/AC-2, REQ-004/AC-4]
depends_on: [TASK-011]
milestone: M1
---

## Objetivo

As specs lidas viram um grafo (nós e arestas) serializado num JSON estável e versionado.

## Plano

1. Criar o pacote `graph` com nós (`requirement`, `criterion`, `task`) e arestas (`implements`, `covers`, `depends_on`, `has_criterion`).
2. Serializar com Jackson, com `schemaVersion` e ordem estável.
3. Documentar o formato em `specs/README.md` ou num arquivo próprio.

## Testes

- Teste do formato: campos obrigatórios em nós e arestas (AC-2).
- Teste de estabilidade: duas gerações seguidas dão o mesmo texto (AC-4).

## Definição de pronto

- [ ] Formato documentado.
- [ ] Merge na `main` com `Refs: TASK-012`.
