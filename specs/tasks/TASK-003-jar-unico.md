---
id: TASK-003
title: Jar único com backend e frontend
status: todo
implements: [REQ-001]
covers: [REQ-001/AC-1, REQ-001/AC-2]
depends_on: [TASK-001, TASK-002]
milestone: M0
---

## Objetivo

Um único comando do Maven compila o frontend, empacota tudo num jar e esse jar serve a tela e a API.

## Plano

1. Fazer o build do Maven chamar o build do frontend.
2. Copiar o resultado do frontend para os recursos estáticos do Spring Boot.
3. Documentar o comando de build no AGENTS.md.

## Testes

- Teste de integração: `GET /` devolve o `index.html` do frontend.
- Teste de integração: `GET /api/status` continua respondendo com o frontend empacotado.

## Definição de pronto

- [ ] `./mvnw verify` na raiz gera o jar e passa todos os testes.
- [ ] `java -jar` sobe a aplicação e a tela abre no navegador.
- [ ] Merge na `main` com `Refs: TASK-003`.
