---
id: TASK-018
title: Servidor só aceita conexões locais
status: done
implements: [REQ-010]
covers: [REQ-010/AC-5]
depends_on: []
milestone: M1
---

## Objetivo

O servidor passa a escutar só em `127.0.0.1`. Hoje ele escuta em todas as interfaces, e qualquer máquina na mesma rede consegue ler as specs pela API.

## Plano

1. `server.address=127.0.0.1` no `application.properties`.
2. Documentar no README como trocar, para quem precisar de outro endereço.

## Testes

- Teste de integração: o servidor sobe ligado ao endereço local (AC-5).

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-018`.
