---
id: TASK-031
title: Grafo ao vivo no servidor (eventos)
status: done
implements: [REQ-009]
covers: [REQ-009/AC-2, REQ-009/AC-3, REQ-009/AC-4]
depends_on: [TASK-030]
milestone: M3
---

## Objetivo

O servidor observa o repositório e avisa, por Server-Sent Events, quando o grafo muda.

## Plano

1. `LiveGraph` observa a pasta (nome, data e tamanho dos arquivos, mais a ponta da `main`) e espera os arquivos pararem de mudar antes de montar o grafo.
2. `GET /api/graph/events` manda o evento `graph` com o resumo (`added`, `removed`, `changed`) ou os `errors`.
3. A observação só começa na primeira conexão.

## Testes

- Edição de spec gera um evento com o que mudou; uma rajada gera um evento só; spec quebrada manda os erros.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-031`.
