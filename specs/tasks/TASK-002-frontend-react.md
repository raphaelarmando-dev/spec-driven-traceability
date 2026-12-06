---
id: TASK-002
title: Frontend React com Vite
status: done
implements: [REQ-001]
covers: [REQ-001/AC-1]
depends_on: [TASK-001]
milestone: M0
---

## Objetivo

Ter o frontend criado em `frontend/` com React, TypeScript e Vite, compilando e com testes rodando.

## Plano

1. Criar o projeto com o template React + TypeScript do Vite.
2. Configurar o Vitest e a Testing Library.
3. Criar uma tela inicial mínima com o nome da ferramenta.

## Testes

- Teste de componente: a tela inicial renderiza o nome da ferramenta.

## Definição de pronto

- [x] `npm run build` e `npm test` passam em `frontend/`.
- [x] Testes marcados com os critérios que cobrem.
- [x] Merge na `main` com `Refs: TASK-002`.
