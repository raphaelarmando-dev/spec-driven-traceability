---
id: TASK-020
title: Impacto de uma mudança num requisito ou arquivo
status: doing
implements: [REQ-013]
covers: [REQ-013/AC-1, REQ-013/AC-2]
depends_on: [TASK-019]
milestone: M2
---

## Objetivo

Dado um requisito ou um arquivo, o Noisy Boy lista tudo o que a mudança afeta, com o caminho no grafo que liga cada item.

## Plano

1. No pacote `plan`, uma busca em largura sobre o grafo da TASK-016, guardando de onde veio cada nó para montar o caminho.
2. A partir de um requisito, a busca segue `has_criterion`, `implements` e `covers` (ao contrário), `tested_by` e `changed` (AC-1). `depends_on` fica de fora.
3. A partir de um arquivo, segue `changed` ao contrário até as tarefas, e delas os critérios e requisitos que elas cobrem (AC-2).
4. Comando `impact <pasta> <id>` com JSON versionado, e `GET /api/impact?id=...` com o mesmo JSON (por parâmetro, porque o ID de arquivo tem barras; ID desconhecido dá 404).

## Testes

- Impacto de um requisito num grafo pequeno montado no teste: critérios, tarefas, testes e arquivos, cada um com o caminho (AC-1).
- Impacto de um arquivo: tarefas que o mudaram e os requisitos e critérios em risco (AC-2).
- Um nó alcançável por dois caminhos aparece uma vez, com o caminho mais curto.
- API: o mesmo JSON do comando, e 404 para ID desconhecido.

## Definição de pronto

- [ ] Merge na `main` com `Refs: TASK-020`.
