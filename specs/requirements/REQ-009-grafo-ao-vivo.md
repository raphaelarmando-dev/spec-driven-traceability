---
id: REQ-009
title: Grafo ao vivo
type: functional
status: implemented
priority: should
milestone: M3
depends_on: [REQ-004, REQ-007]
---

## Contexto

Hoje o grafo é lido de novo só quando alguém chama o comando ou abre a tela. Quando agentes de IA trabalham no repositório, specs, testes e commits mudam o tempo todo, e a tela e o orquestrador precisam saber disso sem ninguém pedir.

O Noisy Boy observa a pasta do repositório e o git. Quando algo muda, ele monta o grafo de novo e avisa quem está ouvindo por uma conexão de eventos (Server-Sent Events), que funciona no navegador sem biblioteca extra.

## Requisito

Como mantenedor ou orquestrador, quero que o grafo se atualize sozinho quando uma spec, um teste ou o histórico da `main` mudar, e ser avisado de cada atualização.

## Critérios de aceite

- **AC-1:** Dado o app aberto, quando uma spec, um teste ou um commit novo na `main` muda o grafo, então a tela mostra o grafo novo em até 2 segundos, sem recarregar a página.
- **AC-2:** Dada uma conexão em `GET /api/graph/events`, quando o grafo muda, então chega um evento com o `schemaVersion` e um resumo do que mudou (itens adicionados, removidos e alterados).
- **AC-3:** Dada uma rajada de mudanças (por exemplo, um `git checkout`), quando os arquivos param de mudar, então o grafo é montado uma vez só, não uma vez por arquivo.
- **AC-4:** Dada uma spec quebrada no meio da edição, quando o grafo não pode ser montado, então o evento traz os erros e o último grafo válido continua na tela.

## Fora de escopo

- Branches além da `main`.
- Guardar o histórico de versões do grafo.
- Mensageria entre serviços (fila, broker): fica para o orquestrador.
