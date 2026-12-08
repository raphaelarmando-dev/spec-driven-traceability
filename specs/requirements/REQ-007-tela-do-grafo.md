---
id: REQ-007
title: Tela do grafo
type: functional
status: approved
priority: should
milestone: M1
depends_on: [REQ-004, REQ-002]
---

## Contexto

O JSON serve a scripts; pessoas entendem melhor o grafo desenhado. A tela usa o mesmo núcleo da linha de comando, então os dois mostram sempre a mesma coisa.

## Requisito

Como mantenedor, quero ver o grafo de rastreabilidade na interface do Noisy Boy e consultar os detalhes de cada item.

## Critérios de aceite

- **AC-1:** Dado o app aberto, quando eu entro na tela do grafo, então vejo os nós e as arestas, com a identidade visual do REQ-002.
- **AC-2:** Dado um nó, quando eu clico nele, então vejo os detalhes: ID, título, status e arquivo.
- **AC-3:** Dada a API `GET /api/graph`, quando ela é chamada, então devolve o mesmo JSON do comando `graph`.

## Fora de escopo

- Editar o grafo ou as specs pela tela.
- Filtros e buscas avançadas.
