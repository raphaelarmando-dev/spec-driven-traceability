---
id: TASK-026
title: Drift na tela e abrir no editor
status: done
implements: [REQ-008, REQ-011]
covers: [REQ-008/AC-1, REQ-008/AC-2, REQ-008/AC-3, REQ-008/AC-4, REQ-011/AC-2]
depends_on: [TASK-025]
milestone: M2
---

## Objetivo

Ver na árvore o que está com drift ou quebrado, com os commits que causaram o drift, e abrir qualquer item no editor com um clique.

## Plano

1. O JSON ganha `root` e a `line` do marcador nos testes, opcionais.
2. O painel de detalhes tem o link `vscode://` ou `idea://`, com a escolha guardada no navegador.
3. A árvore marca `[drift]` e o painel lista os commits.

## Testes

- Link por editor e linha, caminho fora do repositório recusado, escolha lembrada e commits do drift na tela.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-026`.
