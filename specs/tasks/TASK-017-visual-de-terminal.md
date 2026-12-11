---
id: TASK-017
title: Visual de terminal azul
status: doing
implements: [REQ-002]
covers: [REQ-002/AC-1, REQ-002/AC-2, REQ-002/AC-3, REQ-002/AC-4, REQ-002/AC-5]
depends_on: [TASK-016]
milestone: M1
---

## Objetivo

O app inteiro passa para o visual de terminal azul do REQ-002, começando pela tela inicial.

## Plano

1. Trocar os tokens de cor pelos do terminal e aplicar na tela inicial (sem kanji e sem pinceladas).
2. Tela inicial em estilo HUD: moldura com cantos cortados, grade hexagonal, coluna de dados, radar, prancha técnica (blueprint) da cadeia requisito → tarefa → teste → arquivo e os números reais do repositório (de `GET /api/graph`). Um espaço fica reservado para uma figura autoral (TASK-009).
3. Texto escrito da árvore e do painel de detalhes em amarelo LED; os IDs continuam azuis.
4. Remover a fonte Audiowide (`@fontsource/audiowide`) e usar a monoespaçada do sistema.
5. Gerar a nova imagem de capa do README a partir do jar.

## Testes

- Os testes de `VisualIdentity.test.tsx` passam a valer para os tokens novos (AC-1 a AC-5), incluindo o amarelo LED.
- Os enfeites do HUD (prancha, radar, coluna de dados, topo e espaço reservado) ficam escondidos do leitor de tela (AC-2).
- A home mostra as contagens e a cobertura reais e continua funcionando sem a API.
- Na árvore, títulos e critérios usam o estilo LED e os IDs não (AC-1).

## Verificação manual (2026-12-10)

No jar, a home HUD e a árvore aparecem no terminal azul com o texto em LED, e a home mostra 14 requisitos, 18 tarefas, 71 testes, 127 arquivos e 23/59 critérios. Em 360, 900 e 1440 px não há rolagem horizontal. A prancha e o radar são desenhos originais do projeto.

## Definição de pronto

- [ ] Merge na `main` com `Refs: TASK-017`.
