---
id: REQ-001
title: Base do projeto com build, testes e CI
type: non-functional
status: implemented
priority: must
milestone: M0
depends_on: []
---

## Contexto

Antes de qualquer funcionalidade, o projeto precisa compilar, rodar os testes e validar cada mudança automaticamente. Sem isso, fica fácil subir código quebrado e a rastreabilidade perde valor.

## Requisito

Como mantenedor, quero que o backend e o frontend compilem e rodem os testes com um único comando, tanto na minha máquina quanto no CI, para ter segurança a cada mudança.

## Critérios de aceite

- **AC-1:** Dado um clone limpo com as ferramentas do `mise.toml`, quando eu rodo o comando de build, então o backend e o frontend compilam e todos os testes passam.
- **AC-2:** Dado o jar gerado, quando eu o executo, então a aplicação sobe, responde a um endpoint de status e serve a tela inicial do frontend.
- **AC-3:** Dada uma mudança com um teste falhando, quando eu tento fazer commit, então o hook `pre-commit` bloqueia o commit e mostra o teste que falhou.
- **AC-4:** Dado um push em qualquer branch, quando o CI roda, então ele compila, testa, roda o lint e a varredura de segredos, e o resultado aparece na aba Actions.
- **AC-5:** Dado o README do repositório, quando alguém o abre, então vê o selo (badge) com o estado do CI na `main`.
- **AC-6:** Dado um jar novo no lugar de um antigo, quando eu abro a aplicação no mesmo navegador, então vejo a versão nova da tela sem limpar o cache, e o jar contém só os arquivos do build atual do frontend.

## Fora de escopo

- Pipeline de release (CD), `jpackage` e o zip com `.exe`.
- Imagem Docker.
- Qualquer funcionalidade de leitura de specs ou de grafo (M1).
