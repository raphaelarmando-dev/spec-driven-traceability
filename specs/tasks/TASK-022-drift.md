---
id: TASK-022
title: Detectar drift entre spec e código
status: done
implements: [REQ-011]
covers: [REQ-011/AC-1, REQ-011/AC-2, REQ-011/AC-3, REQ-011/AC-4]
depends_on: [TASK-014, TASK-020]
milestone: M2
---

## Objetivo

O grafo marca as tarefas e os critérios cujo código mudou na `main` depois da última mudança na spec, com os commits que causaram isso.

## Plano

1. Andar pela `main` do commit mais novo para o mais antigo; cada tarefa junta os commits que mudaram o código dela até achar um que mudou a spec.
2. Em Java e TypeScript, comparar o código sem comentários e sem formatação.
3. Documentação, imagens e lock files não contam.
4. O JSON ganha o campo opcional `drift`.

## Testes

- Spec e código no mesmo commit não é drift; código mudado depois é; atualizar a spec remove; formatação e comentário não contam.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-022`.
