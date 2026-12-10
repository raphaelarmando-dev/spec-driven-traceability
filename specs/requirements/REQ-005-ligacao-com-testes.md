---
id: REQ-005
title: Ligação dos critérios de aceite com os testes
type: functional
status: implemented
priority: must
milestone: M1
depends_on: [REQ-004]
---

## Contexto

Os testes já carregam o ID do critério que provam: `@Tag("REQ-001/AC-2")` no JUnit e `[REQ-001/AC-2]` no nome do teste no Vitest. Ler esses marcadores fecha a ponta "teste" do grafo e mostra quais critérios estão cobertos.

## Requisito

Como mantenedor, quero ver no grafo quais testes provam cada critério de aceite e quais critérios ainda não estão cobertos.

## Critérios de aceite

- **AC-1:** Dado um teste com o marcador de um critério (Java ou TypeScript), quando o grafo é montado, então existe uma aresta do critério para o teste, com o arquivo e o nome do teste.
- **AC-2:** Dado um marcador que aponta para um critério inexistente, quando o grafo é montado, então o problema é reportado com o arquivo do teste.
- **AC-3:** Dado um critério, quando o grafo é montado, então ele informa se o critério está coberto, pela regra do `specs/README.md`.

## Fora de escopo

- Rodar os testes ou ler o resultado deles (passou ou falhou).
- Outras linguagens além de Java e TypeScript.
