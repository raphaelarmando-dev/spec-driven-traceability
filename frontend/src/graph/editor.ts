// Link que o navegador entrega ao editor. O servidor não executa programa nenhum (REQ-008)
export type Editor = 'vscode' | 'idea'

const KEY = 'noisy-boy.editor'

export function savedEditor(): Editor {
  return localStorage.getItem(KEY) === 'idea' ? 'idea' : 'vscode'
}

export function saveEditor(editor: Editor) {
  localStorage.setItem(KEY, editor)
}

// null quando não há o que abrir ou o caminho sairia da pasta do repositório
export function editorLink(editor: Editor, root: string | undefined, file: string | undefined, line?: number) {
  if (!root || !file || file.startsWith('/') || file.includes(':') || file.split('/').includes('..')) return null
  const path = `${root.replace(/\/$/, '')}/${file}`
  const encoded = (value: string) => encodeURI(value).replace(/#/g, '%23').replace(/\?/g, '%3F').replace(/&/g, '%26')
  if (editor === 'idea') {
    return `idea://open?file=${encoded(path)}${line ? `&line=${line}` : ''}`
  }
  // Caminho Linux já começa com "/", o do Windows não
  return `vscode://file${path.startsWith('/') ? '' : '/'}${encoded(path)}${line ? `:${line}` : ''}`
}
