// Formato do JSON de GET /api/graph (o mesmo do comando "graph"; ver specs/README.md)
export type GraphNodeType = 'requirement' | 'criterion' | 'task' | 'test' | 'file'

export interface DriftCommit {
  commit: string
  date: string
  author: string
  message: string
  files: string[]
}

export interface GraphNode {
  id: string
  type: GraphNodeType
  title?: string
  status?: string
  file?: string
  text?: string
  result?: 'passed' | 'failed' | 'skipped' | 'not_run' | 'stale'
  proof?: 'proven' | 'broken' | 'unproven'
  line?: number
  drift?: DriftCommit[]
  covered?: boolean
}

export interface GraphEdge {
  from: string
  to: string
  type: string
}

export interface TraceGraph {
  schemaVersion: number
  root?: string
  nodes: GraphNode[]
  edges: GraphEdge[]
}
