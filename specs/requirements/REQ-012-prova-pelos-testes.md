---
id: REQ-012
title: Prova dos critérios pelos resultados dos testes
type: functional
status: implemented
priority: must
milestone: M2
depends_on: [REQ-005]
---

## Contexto

Hoje um critério é "coberto" quando as tarefas dele estão `done`, e o grafo mostra os testes que têm o marcador dele. Mas isso só prova que alguém prometeu: um teste com o marcador pode estar falhando, desativado ou nem ter rodado.

Os frameworks de teste já gravam relatórios: JUnit gera XML (Surefire) e o Vitest gera JSON. Lendo esses relatórios, o Noisy Boy separa o prometido do provado.

## Requisito

Como mantenedor, quero ver para cada critério se ele está provado por testes que rodaram e passaram, e não só se uma tarefa diz que ele está pronto.

## Critérios de aceite

- **AC-1:** Dados os relatórios de teste do último build (JUnit XML e JSON do Vitest), quando o grafo é montado, então cada teste com marcador ganha o resultado: passou, falhou, foi pulado ou não rodou.
- **AC-2:** Dado um critério, quando todos os testes com o marcador dele passaram e existe pelo menos um, então ele aparece como provado; se algum falhou, como quebrado; se nenhum rodou, como não provado.
- **AC-3:** Dado um critério coberto por tarefas `done` mas não provado, quando eu vejo a tela, então ele aparece em destaque como uma promessa sem prova.
- **AC-4:** Dado um relatório mais antigo que o último commit que mudou o teste, quando ele é lido, então o resultado aparece como desatualizado, não como passou.
- **AC-5:** Dado o comando `check`, quando existe critério quebrado, então ele termina com código de saída diferente de 0.

## Fora de escopo

- Rodar os testes: o Noisy Boy só lê os relatórios que o build já gerou.
- Cobertura de linhas (JaCoCo) neste requisito.
