---
id: REQ-003
title: Leitura das specs do repositório
type: functional
status: implemented
priority: must
milestone: M1
depends_on: [REQ-001]
---

## Contexto

O grafo de rastreabilidade nasce das specs. Antes de desenhar qualquer coisa, o Noisy Boy precisa ler os arquivos de `specs/requirements` e `specs/tasks` de um repositório e transformá-los em dados confiáveis. Specs com erro são comuns enquanto se escreve, então a leitura não pode quebrar no primeiro problema.

## Requisito

Como mantenedor, quero que o Noisy Boy leia as specs de um repositório e me diga o que está errado nelas, para confiar no grafo que sai dessa leitura.

## Critérios de aceite

- **AC-1:** Dado um repositório com specs válidas, quando a leitura roda, então cada requisito, tarefa e critério de aceite (`AC-n`) vira um item com os campos do front matter e o título.
- **AC-2:** Dado um arquivo com front matter inválido (campo obrigatório faltando, status desconhecido ou YAML quebrado), quando a leitura roda, então ela continua com os outros arquivos e reporta o erro com o caminho do arquivo e o motivo.
- **AC-3:** Dada uma referência a um ID que não existe (em `implements`, `covers` ou `depends_on`), quando a leitura roda, então o erro é reportado com o arquivo de origem.
- **AC-4:** Dado o próprio repositório do Noisy Boy, quando a leitura roda, então todas as specs dele são lidas sem erro.

## Fora de escopo

- Editar ou criar specs pela ferramenta.
- Ler outros formatos além de Markdown com front matter YAML.
