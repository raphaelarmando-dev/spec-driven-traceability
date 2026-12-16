---
id: TASK-027
title: Botão de idioma PT/EN
status: done
implements: [REQ-016]
covers: [REQ-016/AC-1, REQ-016/AC-2]
depends_on: [TASK-026]
milestone: M2
---

## Objetivo

Alternar a interface entre inglês e português.

## Plano

1. Dicionário pequeno em `i18n.ts`, sem biblioteca, e um botão nas duas telas.
2. A escolha fica guardada no navegador.

## Testes

- Trocar o idioma muda os textos; a escolha é lembrada.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-027`.
