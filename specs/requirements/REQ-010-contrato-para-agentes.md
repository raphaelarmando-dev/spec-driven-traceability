---
id: REQ-010
title: Contrato para agentes de IA e orquestradores
type: functional
status: implemented
priority: should
milestone: M3
depends_on: [REQ-004, REQ-009]
---

## Contexto

O Noisy Boy é a fonte da verdade e o fiscal do desenvolvimento guiado por specs. Ele não chama modelos de IA: quem executa as tarefas são agentes de IA, coordenados por um orquestrador (por exemplo, o projeto Twin Cities). O orquestrador precisa perguntar ao Noisy Boy o que cada tarefa deve entregar e, depois, se ela entregou.

Decisão de 2026-12-10: a IA fica fora do Noisy Boy. Isso evita chaves de API e custo dentro da ferramenta e deixa cada projeto com uma responsabilidade clara.

## Requisito

Como orquestrador de agentes, quero obter o contexto completo de uma tarefa e verificar a entrega dela por um contrato JSON versionado, para distribuir o trabalho e aceitar ou devolver o resultado.

## Critérios de aceite

- **AC-1:** Dada uma tarefa, quando o orquestrador chama `GET /api/tasks/{id}/context`, então recebe a tarefa, os requisitos e critérios que ela cobre, as dependências e se estão `done`, os arquivos já ligados a ela e os testes de cada critério.
- **AC-2:** Dada uma tarefa, quando o orquestrador chama `GET /api/tasks/{id}/verification`, então recebe, para cada critério coberto, se existe teste com o marcador dele, e a lista do que falta para a tarefa poder ser `done`.
- **AC-3:** Dada a lista de tarefas, quando o orquestrador pede as tarefas prontas para começar, então recebe só as `todo` cujas dependências estão todas `done`.
- **AC-4:** Dado o contrato, quando ele muda de um jeito que quebra quem já o lê, então o `schemaVersion` sobe, como no JSON do grafo.
- **AC-5:** Dado o app rodando, quando alguém de outra máquina tenta chamar a API, então a chamada é recusada: o servidor só aceita conexões locais. Este critério sai antes do resto, na TASK-018, porque hoje o servidor aceita conexões de qualquer máquina da rede.

## Fora de escopo

- Executar agentes, chamar modelos de IA ou guardar chaves de API.
- Mudar specs ou status de tarefas pela API (o git continua sendo a fonte da verdade).
- Servidor MCP (pode vir depois, em cima deste mesmo contrato).
