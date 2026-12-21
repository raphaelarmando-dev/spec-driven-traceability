---
id: TASK-032
title: Tela que se atualiza sozinha
status: done
implements: [REQ-009]
covers: [REQ-009/AC-1, REQ-009/AC-4]
depends_on: [TASK-031]
milestone: M3
---

## Objetivo

A tela de rastreabilidade mostra o grafo novo assim que o servidor avisa, sem recarregar a página.

## Plano

1. A tela abre `GET /api/graph/events` e busca o grafo de novo a cada evento de mudança.
2. Evento com erros mostra um aviso e mantém o último grafo válido.
3. A conexão fecha quando a tela fecha.

## Testes

- O grafo novo aparece depois do evento; erros não derrubam o grafo da tela; a conexão é fechada.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-032`.
