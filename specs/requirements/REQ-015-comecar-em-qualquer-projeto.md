---
id: REQ-015
title: Começar a usar em qualquer projeto
type: functional
status: implemented
priority: should
milestone: M2
depends_on: [REQ-003]
---

## Contexto

Para usar a ferramenta num projeto novo, era preciso copiar o formato das specs deste repositório e escrever o título dos critérios em português.

## Requisito

Como mantenedor de outro projeto, quero criar a estrutura inicial com um comando e escrever as specs em inglês ou em português.

## Critérios de aceite

- **AC-1:** Dada uma pasta sem `specs/`, quando eu rodo `init`, então são criados um requisito e uma tarefa de exemplo que a ferramenta lê sem erros.
- **AC-2:** Dada uma pasta que já tem `specs/`, quando eu rodo `init`, então nada é alterado.
- **AC-3:** Dado um requisito com o título `## Acceptance criteria`, quando ele é lido, então os critérios valem como os de `## Critérios de aceite`.

## Fora de escopo

- Traduzir specs existentes.
- Criar o repositório git.
