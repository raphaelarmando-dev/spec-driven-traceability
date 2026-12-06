---
id: TASK-009
title: Emblema autoral na tela inicial
status: blocked
implements: [REQ-002]
covers: []
depends_on: [TASK-008]
milestone: M1
---

## Objetivo

A tela inicial ganha um emblema próprio acima do logotipo, desenhado pelo mantenedor e convertido em SVG.

## Bloqueio

Aguarda o desenho do mantenedor. As tentativas de desenhar o emblema direto em SVG não ficaram boas e saíram da TASK-008.

## Plano

1. Converter o desenho em SVG inline, com as cores vindas dos tokens CSS.
2. Marcar o SVG como decorativo (`aria-hidden`), para o título acessível continuar "Noisy Boy".
3. Ajustar o espaçamento do bloco central e conferir de novo as larguras de 360, 768 e 1920 px.

## Testes

- Os testes do REQ-002 continuam passando (acessibilidade, recursos externos e movimento reduzido).
- O emblema é original: nada copiado de pôsteres, personagens ou logotipos de terceiros (conferido na revisão do diff).

## Definição de pronto

- [ ] Desenho recebido e convertido.
- [ ] Testes passando e verificação manual registrada.
- [ ] Merge na `main` com `Refs: TASK-009`.
