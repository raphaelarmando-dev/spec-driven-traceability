---
id: REQ-002
title: Identidade visual da interface
type: non-functional
status: implemented
priority: should
milestone: M0
depends_on: [REQ-001]
---

## Contexto

O Noisy Boy tem a cara de um terminal hacker e tecnológico: fundo azul quase preto com uma grade discreta, fonte monoespaçada, texto azul-ciano com leve brilho, linhas de varredura e cursor piscando. O texto escrito (nome, títulos e critérios) fica em amarelo LED, e os IDs ficam em azul. Elementos em japonês, também em amarelo LED, e molduras e linhas em roxo completam a identidade, sempre com cara de terminal de agência ou hacker. A tela inicial é um painel HUD de ficção científica: moldura com cantos cortados, grade hexagonal, coluna de dados, radar e uma prancha técnica (blueprint) da cadeia de rastreabilidade, com os números reais do repositório. É uma ferramenta de trabalho, então a leitura vem antes do efeito. A identidade precisa ser consistente em todas as telas, legível e funcionar sem internet, porque a ferramenta é um app desktop.

Decisão de 2026-12-10: substitui a identidade anterior (azul-marinho, pinceladas violeta, kanji em amarelo LED), que ficou com cara de videogame. O âmbar foi descartado na mesma data: lembrava demais o projeto Twin Cities.

## Requisito

Como usuário, quero uma interface com a identidade visual do Noisy Boy que seja legível, responsiva e acessível, para que a ferramenta seja agradável de usar e reconhecível.

## Critérios de aceite

- **AC-1:** Dada a paleta definida em variáveis CSS (tokens), quando o texto de leitura é exibido sobre o fundo, então o contraste é de pelo menos 4,5:1 (WCAG AA).
- **AC-2:** Dado um leitor de tela, quando ele percorre a tela inicial, então o título acessível é "Noisy Boy" e os textos decorativos são ignorados.
- **AC-3:** Dada qualquer largura de tela entre 360 px e 1920 px, quando a tela inicial é exibida, então nada fica cortado e não aparece rolagem horizontal.
- **AC-4:** Dado um sistema com "reduzir movimento" ativado, quando a tela é exibida, então nenhuma animação roda.
- **AC-5:** Dado o build do frontend, quando ele é inspecionado, então não há fontes, imagens nem scripts carregados de servidores externos, e não há arte de terceiros (personagens, logotipos ou ilustrações protegidas).

## Fora de escopo

- Fontes empacotadas: o app usa a fonte monoespaçada do sistema.
