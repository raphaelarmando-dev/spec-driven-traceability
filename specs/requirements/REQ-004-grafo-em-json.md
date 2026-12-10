---
id: REQ-004
title: Grafo de rastreabilidade em JSON pela linha de comando
type: functional
status: implemented
priority: must
milestone: M1
depends_on: [REQ-003]
---

## Contexto

A primeira forma de usar o grafo é pela linha de comando: rápida de testar, fácil de usar em scripts e no CI. O JSON também é o contrato que um orquestrador de agentes vai consumir no futuro, então o formato precisa ser estável e versionado.

## Requisito

Como mantenedor, quero gerar o grafo de rastreabilidade de um repositório em JSON com um comando, para usar o resultado em scripts, no CI e em outras ferramentas.

## Critérios de aceite

- **AC-1:** Dado o comando `java -jar noisy-boy.jar graph <pasta>`, quando ele roda, então imprime o grafo em JSON (nós e arestas) e termina sem subir o servidor web.
- **AC-2:** Dado o JSON gerado, quando ele é lido, então tem o campo `schemaVersion`, e cada nó tem `id` e `type` e cada aresta tem `from`, `to` e `type`.
- **AC-3:** Dado um repositório com erros de leitura, quando o comando roda, então ele sai com código diferente de 0 e lista os erros na saída de erro.
- **AC-4:** Dado o mesmo repositório sem mudanças, quando o comando roda duas vezes, então as duas saídas são idênticas.

## Fora de escopo

- O comando `check` e o aviso de drift (M2).
- Outros formatos de saída (CSV, Graphviz).
