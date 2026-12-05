---
id: TASK-001
title: Backend Spring Boot com endpoint de status
status: doing
implements: [REQ-001]
covers: [REQ-001/AC-1, REQ-001/AC-2]
depends_on: []
milestone: M0
---

## Objetivo

Ter o backend criado, compilando com o Maven Wrapper e respondendo a um endpoint de status, com as versões das ferramentas fixadas no `mise.toml`.

## Plano

1. Fixar Java 25 e Node 26 no `mise.toml` e criar o `.gitignore`.
2. Criar o projeto Spring Boot em `backend/` com o Maven Wrapper.
3. Criar `GET /api/status`, que devolve o nome e a versão da aplicação.

## Testes

- A aplicação sobe no teste (contexto do Spring carrega).
- Teste unitário do controller de status.
- Teste de integração com MockMvc: `GET /api/status` responde 200 com nome e versão.

## Definição de pronto

- [ ] `./mvnw verify` passa em `backend/`.
- [ ] Testes marcados com os critérios que cobrem.
- [ ] Merge na `main` com `Refs: TASK-001`.
