---
id: REQ-008
title: Abrir o item no editor
type: functional
status: implemented
priority: should
milestone: M1
depends_on: [REQ-007]
---

## Contexto

A tela de rastreabilidade mostra onde está cada requisito, tarefa, teste e arquivo, mas para ler ou mudar o conteúdo é preciso procurar o arquivo na mão. Um clique deve levar direto ao lugar certo no editor.

O jeito mais seguro é um link que o navegador entrega ao editor (`vscode://file/<caminho>:<linha>`, e o equivalente do IntelliJ). Assim o servidor não executa programas a pedido de uma página web.

## Requisito

Como mantenedor, quero abrir no meu editor, com um clique, o arquivo de qualquer item da árvore, já na linha certa quando ela for conhecida.

## Critérios de aceite

- **AC-1:** Dado um item com arquivo, quando eu clico em "abrir no editor", então o editor escolhido abre esse arquivo pelo caminho absoluto.
- **AC-2:** Dado um teste, quando ele é aberto, então o editor vai para a linha onde o marcador do critério está.
- **AC-3:** Dada a escolha de editor (VS Code ou IntelliJ), quando eu volto ao app depois, então a escolha continua a mesma.
- **AC-4:** Dado o JSON do grafo, quando ele inclui a raiz do repositório e a linha dos testes, então esses campos são opcionais e o `schemaVersion` continua 1.

## Fora de escopo

- O servidor executar o editor ou qualquer outro programa.
- Abrir arquivos fora da pasta do repositório.
- Abrir o arquivo no GitHub (pode virar outro requisito).
