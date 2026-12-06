---
id: TASK-004
title: Hooks locais de pre-commit e pre-push
status: done
implements: [REQ-001]
covers: [REQ-001/AC-3]
depends_on: [TASK-003]
milestone: M0
---

## Objetivo

Tornar difícil fazer commit ou push de código quebrado na máquina local.

## Plano

1. Etiquetar com `@Tag("integration")` os testes que sobem o Spring. O que não tem a etiqueta é teste unitário.
2. Criar `.githooks/pre-commit`, que roda os testes unitários do backend (sem o Node do Maven) e os testes do frontend.
3. Criar `.githooks/pre-push`, que roda a suíte completa (`./mvnw verify`).
4. Documentar a ativação (`git config core.hooksPath .githooks`), a etiqueta e o `--no-verify` no AGENTS.md.

## Testes

- Verificação manual registrada nesta tarefa: com um teste quebrado de propósito, o commit é bloqueado e a saída mostra o teste que falhou. Depois, o teste é restaurado.

## Definição de pronto

- [x] Hooks funcionando no Git Bash e no PowerShell (Git for Windows).
- [x] Verificação manual registrada.
- [x] Merge na `main` com `Refs: TASK-004`.

## Verificação manual (2026-12-06)

Hooks ativados com `git config core.hooksPath .githooks`. Em cada caso, um teste foi quebrado de propósito e depois restaurado.

| Cenário | Terminal | Resultado |
|---|---|---|
| Teste unitário do backend quebrado, `git commit` | Git Bash | bloqueado (`exit 1`), mostra `expected: "9.9.9" but was: "1.2.3"` |
| O mesmo | PowerShell | bloqueado (`exit 1`), mesma mensagem |
| Teste do frontend quebrado, `git commit` | Git Bash | backend `ok`, frontend `FALHOU`, bloqueado (`exit 1`) |
| Teste de integração quebrado, `pre-commit` | Git Bash | passa (`exit 0`): ele não roda testes de integração |
| O mesmo, `pre-push` | Git Bash | bloqueado (`exit 1`), mostra o `<title>` esperado |
| Tudo restaurado, `pre-push` | Git Bash | `ok` (`exit 0`) |
| Tudo restaurado, `pre-commit` | Git Bash | `ok` (`exit 0`), cerca de 18 s |

O `pre-push` foi executado direto (`sh .githooks/pre-push`), porque ainda não existe repositório remoto para receber um push.

### Bug achado na verificação

Na primeira tentativa, o hook **não bloqueou**: o backend falhou, o frontend rodou e o commit foi criado. A causa estava em `run_step`: depois de um `if` sem `else` cuja condição falha, o `$?` vale 0, e a função devolvia sucesso depois de imprimir "FALHOU". A correção guarda o código de saída logo depois do comando (`"$@"; status=$?`), antes de qualquer `if`. As tentativas seguintes foram todas bloqueadas.
