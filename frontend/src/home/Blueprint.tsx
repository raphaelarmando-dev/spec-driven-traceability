// Prancha técnica decorativa: o caminho da rastreabilidade (requisito → tarefa → teste → arquivo)
// desenhado como blueprint, com cotas e rótulos. Desenho original do projeto.
const columns = [
  { x: 40, label: 'REQ', ja: '仕様', rows: ['REQ-011', 'REQ-012', 'REQ-013'] },
  { x: 160, label: 'TASK', ja: '任務', rows: ['TASK-019', 'TASK-020', 'TASK-021'] },
  { x: 280, label: 'TEST', ja: '試験', rows: ['drift', 'proof', 'impact'] },
  { x: 400, label: 'FILE', ja: '記録', rows: ['git/', 'report/', 'graph/'] },
]

const rowY = [96, 176, 256]
const box = { width: 84, height: 34 }

function Blueprint() {
  return (
    <svg className="blueprint" viewBox="0 0 520 380" aria-hidden="true" focusable="false">
      {/* Moldura da prancha e marcas de canto */}
      <rect className="bp__frame" x="8" y="8" width="504" height="364" />
      <path className="bp__mark" d="M8 30 V8 H30 M490 8 H512 V30 M512 350 V372 H490 M30 372 H8 V350" />
      <text className="bp__label" x="20" y="28">FIG.01 // TRACE SCHEMATIC</text>
      <text className="bp__label bp__label--right" x="500" y="28">REV 0.1</text>

      {/* Cabeçalhos das colunas */}
      {columns.map((column) => (
        <g key={column.label}>
          <text className="bp__ja" x={column.x + box.width / 2} y="56" lang="ja" aria-hidden="true">
            {column.ja}
          </text>
          <text className="bp__head" x={column.x + box.width / 2} y="76">
            {column.label}
          </text>
        </g>
      ))}

      {/* Ligações entre as colunas, em linhas retas com cotovelo */}
      {columns.slice(0, -1).map((column, c) =>
        rowY.map((y, r) => {
          const from = column.x + box.width
          const to = columns[c + 1].x
          const target = rowY[(r + c) % rowY.length] + box.height / 2
          const middle = (from + to) / 2
          return (
            <path
              key={`${c}-${r}`}
              className="bp__link"
              d={`M${from} ${y + box.height / 2} H${middle} V${target} H${to}`}
            />
          )
        }),
      )}

      {/* Caixas de cada nó */}
      {columns.map((column) =>
        column.rows.map((row, r) => (
          <g key={`${column.label}-${row}`}>
            <rect className="bp__node" x={column.x} y={rowY[r]} width={box.width} height={box.height} />
            <text className="bp__text" x={column.x + box.width / 2} y={rowY[r] + 21}>
              {row}
            </text>
          </g>
        )),
      )}

      {/* Cota horizontal com as setas e o rótulo */}
      <path className="bp__dim" d="M40 318 H484 M40 312 V324 M484 312 V324" />
      <path className="bp__dim" d="M40 318 l8 -4 v8 Z M484 318 l-8 -4 v8 Z" />
      <text className="bp__label" x="262" y="342" textAnchor="middle">
        SPEC → CODE → PROOF
      </text>

      {/* Mira no nó em destaque */}
      <circle className="bp__target" cx="202" cy="193" r="30" />
      <path className="bp__target" d="M202 155 V170 M202 216 V231 M164 193 H179 M225 193 H240" />
      <text className="bp__label bp__label--led" x="238" y="154">DRIFT?</text>
    </svg>
  )
}

export default Blueprint
