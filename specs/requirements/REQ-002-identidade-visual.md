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

O Noisy Boy tem uma identidade própria: fundo azul-marinho profundo com pinceladas violeta, texto japonês amarelo com brilho de LED, textura de retícula e linhas de varredura, e clima underground e tecnológico. A identidade precisa ser consistente em todas as telas, legível e funcionar sem internet, porque a ferramenta é um app desktop.

## Requisito

Como usuário, quero uma interface com a identidade visual do Noisy Boy que seja legível, responsiva e acessível, para que a ferramenta seja agradável de usar e reconhecível.

## Critérios de aceite

- **AC-1:** Dada a paleta definida em variáveis CSS (tokens), quando o texto de leitura é exibido sobre o fundo, então o contraste é de pelo menos 4,5:1 (WCAG AA).
- **AC-2:** Dado um leitor de tela, quando ele percorre a tela inicial, então o título acessível é "Noisy Boy" e os textos japoneses decorativos são ignorados.
- **AC-3:** Dada qualquer largura de tela entre 360 px e 1920 px, quando a tela inicial é exibida, então nada fica cortado e não aparece rolagem horizontal.
- **AC-4:** Dado um sistema com "reduzir movimento" ativado, quando a tela é exibida, então nenhuma animação roda.
- **AC-5:** Dado o build do frontend, quando ele é inspecionado, então não há fontes, imagens nem scripts carregados de servidores externos, e não há arte de terceiros (personagens, logotipos ou ilustrações protegidas).

## Fora de escopo

- O design das telas do grafo (M1).
- Fontes além da do logotipo (Audiowide, licença OFL, empacotada no app). O resto usa as fontes do sistema.
