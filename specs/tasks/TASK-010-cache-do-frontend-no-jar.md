---
id: TASK-010
title: Cache correto do frontend servido pelo jar
status: done
implements: [REQ-001]
covers: [REQ-001/AC-6]
depends_on: [TASK-003]
milestone: M0
---

## Objetivo

Depois de trocar o jar por uma versão nova, o navegador mostra a tela nova sem precisar limpar o cache, e o jar só carrega os arquivos do build atual do frontend.

## Contexto

- O build é reproduzível: o Maven grava a mesma data (1980) em todos os arquivos do jar. O Spring usa essa data no cabeçalho `Last-Modified`, então o navegador pergunta "mudou desde 1980?", recebe `304 Not Modified` e reaproveita o `index.html` antigo.
- O `copy-resources` copia o `frontend/dist` para `target/classes/static` sem limpar a pasta antes. Sem `./mvnw clean`, os JS e CSS de builds antigos continuam lá e entram no jar.

## Plano

1. Desligar o `Last-Modified` dos arquivos estáticos e mandar `Cache-Control: no-cache` por padrão (o navegador sempre confere de novo; o `index.html` tem menos de 1 KB).
2. Servir `/assets/**` com `Cache-Control: max-age=31536000, immutable`: o Vite põe um hash no nome desses arquivos, então um conteúdo novo sempre tem um nome novo.
3. Apagar `target/classes/static` no início do build (execução do `maven-clean-plugin`, que já faz parte do Maven) antes de copiar o `dist`.

## Testes

- Integração: `GET /` responde com `Cache-Control` contendo `no-cache` e sem `Last-Modified` (`REQ-001/AC-6`).
- Integração: uma requisição com `If-Modified-Since` de uma data no futuro (2100) recebe `200` com a página, e não `304`. Em `target/classes` os arquivos têm data real, então a data de 1980 do jar não reproduziria o bug; a data futura reproduz o mesmo mecanismo em qualquer ambiente (`REQ-001/AC-6`).
- Integração: um arquivo de `/assets/` responde com `max-age=31536000` e `immutable` (`REQ-001/AC-6`).
- Integração: todo arquivo em `static/assets` é citado pelo `index.html` ou por outro arquivo do build. Nenhum arquivo é sobra de um build antigo (`REQ-001/AC-6`).

## Definição de pronto

- [x] Testes automatizados passando.
- [x] Conferido no navegador: com o jar antigo em cache, o jar novo mostra a tela nova num recarregamento normal.
- [x] Merge na `main` com `Refs: TASK-010`.

## Verificação manual (2026-12-06)

Com o jar gerado pelo `./mvnw verify` rodando na porta 8080 (datas de 1980 dentro do jar):

| Requisição | Antes | Depois |
|---|---|---|
| `GET /` com `If-Modified-Since` de 1980 | `304` (tela antiga no navegador) | `200` |
| Cabeçalhos de `GET /` | `Last-Modified: 1980` | `Cache-Control: no-cache`, sem `Last-Modified` |
| Cabeçalhos de `GET /assets/index-*.js` | `Last-Modified: 1980` | `Cache-Control: max-age=31536000, public, immutable` |
| Arquivos em `static/assets` dentro do jar | 6 (2 sobras de build antigo) | 4 (só o build atual) |
