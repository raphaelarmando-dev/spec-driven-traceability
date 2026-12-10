---
id: REQ-007
title: Tela de rastreabilidade
type: functional
status: implemented
priority: should
milestone: M1
depends_on: [REQ-004, REQ-002]
---

## Contexto

O JSON serve a scripts; pessoas precisam ver a rastreabilidade de forma legível. A pergunta de quem mantém o projeto é "este requisito está entregue e provado?", então a tela é uma árvore por requisito, como o `tree` do terminal. A tela usa o mesmo núcleo da linha de comando, então os dois mostram sempre a mesma coisa.

Decisão de 2026-12-10: a árvore substitui o mapa desenhado (React Flow), que ficou confuso com centenas de nós.

## Requisito

Como mantenedor, quero ver o grafo de rastreabilidade na interface do Noisy Boy e consultar os detalhes de cada item.

## Critérios de aceite

- **AC-1:** Dado o app aberto, quando eu entro na tela de rastreabilidade, então vejo uma árvore por requisito com os seus critérios e, em cada critério, se ele está coberto e quais tarefas, testes e arquivos o ligam, com a identidade visual do REQ-002.
- **AC-2:** Dado um item da árvore, quando eu clico nele, então vejo os detalhes: ID, título, status e arquivo.
- **AC-3:** Dada a API `GET /api/graph`, quando ela é chamada, então devolve o mesmo JSON do comando `graph`.

## Fora de escopo

- Editar o grafo ou as specs pela tela.
- Filtros e buscas avançadas.
- O mapa desenhado do grafo (nós e setas).
