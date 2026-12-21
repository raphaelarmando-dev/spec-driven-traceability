import { createContext, useContext } from 'react'

// Textos da interface (REQ-016). A chave é o próprio texto em inglês; o conteúdo das specs não é traduzido.
export type Language = 'en' | 'pt'

const pt = {
  requirements: 'requisitos',
  tasks: 'tarefas',
  tests: 'testes',
  files: 'arquivos',
  coverage: 'cobertura',
  criteria: 'critérios',
  'criteria covered': 'critérios cobertos',
  'with drift': 'com drift',
  broken: 'quebrados',
  proven: 'provados',
  drift: 'drift',
  Graph: 'Grafo',
  'Spec-driven traceability': 'Rastreabilidade guiada por specs',
  'scanning repository…': 'lendo o repositório…',
  'repository offline': 'repositório fora do ar',
  'Repository status': 'Estado do repositório',
  Traceability: 'Rastreabilidade',
  'Traceability tree': 'Árvore de rastreabilidade',
  '[esc] home': '[esc] início',
  'reading specs, tests and git history…': 'lendo specs, testes e histórico do git…',
  'error: the graph could not be built': 'erro: não foi possível montar o grafo',
  '[proven]': '[provado]',
  '[broken]': '[quebrado]',
  '[promise without proof]': '[promessa sem prova]',
  '[unproven]': '[sem prova]',
  '[drift]': '[drift]',
  'the specs have errors, showing the last valid graph':
    'as specs têm erros; mostrando o último grafo válido',
  'Item details': 'Detalhes do item',
  '── details ──': '── detalhes ──',
  'Close details': 'Fechar detalhes',
  '[ open in editor ]': '[ abrir no editor ]',
  'Commits after the spec': 'Commits depois da spec',
  'changed after the spec': 'mudou depois da spec',
} as const

export type TextKey = keyof typeof pt

const STORAGE_KEY = 'noisy-boy.language'

export function savedLanguage(): Language {
  return localStorage.getItem(STORAGE_KEY) === 'pt' ? 'pt' : 'en'
}

export function saveLanguage(language: Language) {
  localStorage.setItem(STORAGE_KEY, language)
  document.documentElement.lang = language === 'pt' ? 'pt-BR' : 'en'
}

export const LanguageContext = createContext<{ language: Language; toggle: () => void }>({
  language: 'en',
  toggle: () => {},
})

export function useText() {
  const { language } = useContext(LanguageContext)
  return (key: TextKey): string => (language === 'pt' ? pt[key] : key)
}
