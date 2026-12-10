---
id: REQ-014
title: Ligação com o código no nível de classes e métodos
type: functional
status: approved
priority: could
milestone: M3
depends_on: [REQ-006, REQ-011]
---

## Contexto

Ligar uma tarefa a um arquivo inteiro é grosso demais: um arquivo grande muda por vários motivos, e o drift dispara à toa. Lendo o código-fonte, dá para saber quais classes e métodos cada commit mudou e quais métodos os testes de cada critério chamam.

## Requisito

Como mantenedor, quero ver quais classes e métodos pertencem a cada tarefa e critério, para o drift e o impacto apontarem o trecho exato.

## Critérios de aceite

- **AC-1:** Dado um commit com `Refs:`, quando os arquivos Java dele são analisados, então a tarefa fica ligada às classes e métodos que o diff alterou, não só aos arquivos.
- **AC-2:** Dado um teste com marcador, quando o código dele é analisado, então o critério fica ligado aos métodos de produção que o teste chama diretamente.
- **AC-3:** Dado um método ligado a uma tarefa, quando só ele muda depois da spec, então o drift aponta esse método, e mudanças em outros métodos do mesmo arquivo não contam.
- **AC-4:** Dado um arquivo que não pode ser analisado (sintaxe inválida ou linguagem não suportada), quando o grafo é montado, então ele continua ligado no nível do arquivo, com um aviso.

## Fora de escopo

- Linguagens além de Java nesta primeira versão (TypeScript depois).
- Chamadas indiretas (o método que chama o método que chama).
