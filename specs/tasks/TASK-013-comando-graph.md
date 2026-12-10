---
id: TASK-013
title: Comando graph na linha de comando
status: doing
implements: [REQ-004]
covers: [REQ-004/AC-1, REQ-004/AC-3]
depends_on: [TASK-012]
milestone: M1
---

## Objetivo

O mesmo jar roda `graph <pasta>` e imprime o JSON, sem subir o servidor. Sem argumentos, continua abrindo o app.

## Plano

1. Tratar o argumento `graph` na classe principal antes de iniciar o Spring.
2. Imprimir o JSON na saída padrão e os erros na saída de erro, com código de saída diferente de 0 quando houver erro.
3. Atualizar o README e o AGENTS.md com o comando.

## Testes

- Teste que roda o comando numa pasta válida e confere o JSON e o código 0, sem servidor (AC-1).
- Teste com pasta de specs com erro: código diferente de 0 e erros listados (AC-3).

## Definição de pronto

- [ ] Comando documentado.
- [ ] Merge na `main` com `Refs: TASK-013`.
