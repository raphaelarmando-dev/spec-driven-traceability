import type { GraphNode, TraceGraph } from './types.ts'

// Um item da árvore e os seus filhos: requisito → critério → tarefa (→ arquivos) e teste
export interface TreeEntry {
  node: GraphNode
  children: TreeEntry[]
}

export interface Summary {
  requirements: number
  tasks: number
  tests: number
  files: number
  criteria: number
  covered: number
  // Tarefas com drift, critérios provados e quebrados; proof só existe quando há relatórios de teste
  drifted: number
  proven: number
  broken: number
  hasProof: boolean
}

// Monta a árvore a partir do JSON da API. A ordem segue a do JSON, que já vem ordenado.
export function buildTree(graph: TraceGraph): TreeEntry[] {
  const byId = new Map(graph.nodes.map((node) => [node.id, node]))
  const targets = (from: string, type: string) =>
    graph.edges.filter((edge) => edge.from === from && edge.type === type).map((edge) => byId.get(edge.to))
  const sources = (to: string, type: string) =>
    graph.edges.filter((edge) => edge.to === to && edge.type === type).map((edge) => byId.get(edge.from))
  const entries = (nodes: (GraphNode | undefined)[], children: (node: GraphNode) => TreeEntry[] = () => []) =>
    nodes.filter((node) => node !== undefined).map((node) => ({ node, children: children(node) }))

  // As arestas "covers" vão da tarefa para o critério; aqui o caminho é o inverso
  const criterionChildren = (criterion: GraphNode) => [
    ...entries(sources(criterion.id, 'covers'), (task) => entries(targets(task.id, 'changed'))),
    ...entries(targets(criterion.id, 'tested_by')),
  ]

  return entries(
    graph.nodes.filter((node) => node.type === 'requirement'),
    (requirement) => entries(targets(requirement.id, 'has_criterion'), criterionChildren),
  )
}

export function summarize(graph: TraceGraph): Summary {
  const count = (type: GraphNode['type']) => graph.nodes.filter((node) => node.type === type).length
  return {
    requirements: count('requirement'),
    tasks: count('task'),
    tests: count('test'),
    files: count('file'),
    criteria: count('criterion'),
    covered: graph.nodes.filter((node) => node.type === 'criterion' && node.covered).length,
    drifted: graph.nodes.filter((node) => node.type === 'task' && node.drift).length,
    proven: graph.nodes.filter((node) => node.proof === 'proven').length,
    broken: graph.nodes.filter((node) => node.proof === 'broken').length,
    hasProof: graph.nodes.some((node) => node.proof !== undefined),
  }
}
