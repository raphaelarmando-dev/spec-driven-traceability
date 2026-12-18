---
id: REQ-011
title: Drift entre spec e código pelo histórico do git
type: functional
status: implemented
priority: must
milestone: M2
depends_on: [REQ-006]
---

## Contexto

Uma spec diz o que o código deve fazer, mas os dois mudam em momentos diferentes. Quando um arquivo ligado a uma tarefa muda depois da última mudança na spec dessa tarefa, ninguém sabe se o código ainda cumpre o que foi pedido. Esse descompasso é o drift, e é o aviso principal do Noisy Boy.

O histórico do git já tem tudo: quando cada spec e cada arquivo mudaram, em que commit e com que diff.

## Requisito

Como mantenedor, quero saber quais tarefas e critérios estão com drift, ver o que mudou no código depois da spec e decidir se a spec ou o código precisa de ajuste.

## Critérios de aceite

- **AC-1:** Dado um arquivo ligado a uma tarefa, quando ele muda num commit da `main` depois do último commit que mudou a spec da tarefa ou do requisito dela, então a tarefa e os critérios que ela cobre aparecem com drift. Um commit que muda a spec e o código juntos (como o squash da própria tarefa) não causa drift.
- **AC-2:** Dado um item com drift, quando eu consulto o detalhe, então vejo os commits que causaram o drift, com data, autor, mensagem e a lista de arquivos alterados.
- **AC-3:** Dado um item com drift, quando a spec é atualizada num commit novo, então o drift daquele item some.
- **AC-4:** Dada, num arquivo Java ou TypeScript, uma mudança só de formatação ou de comentário (o mesmo código depois de remover espaços e comentários), quando o drift é calculado, então ela não conta como drift.
- **AC-5:** Dado o comando `check`, quando existe drift, então ele lista cada item e termina com código de saída diferente de 0, para o CI poder bloquear o merge.
- **AC-6:** Dado um arquivo de build ou de configuração compartilhado (como `pom.xml`, `package.json` ou `application.properties`), quando ele muda depois da spec de uma tarefa, então isso não conta como drift dela, porque ele muda por qualquer tarefa.
- **AC-7:** Dado um commit que muda o código de uma tarefa e também a spec de outra tarefa ou requisito, quando o drift é calculado, então ele não conta como drift: é a entrega de outra tarefa. Só conta a mudança feita em commit que não mexe em spec nenhuma.

## Fora de escopo

- Corrigir o drift automaticamente.
- Branches além da `main`.
- Ignorar formatação e comentários em outras linguagens: lá qualquer mudança conta.
