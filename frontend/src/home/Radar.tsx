// Radar decorativo. Cada ponto acende quando o ponteiro passa por ele e vai apagando até a volta seguinte.
// Sem animação (reduzir movimento), o ponteiro fica parado e os pontos ficam visíveis.

// Uma volta, em segundos: a mesma duração vale para o ponteiro e para os pontos
const PERIOD = 4

// Ângulo da borda da frente do feixe quando a animação começa (graus, sentido horário a partir do topo)
const BEAM_EDGE = 45

// Posição de cada ponto em coordenadas polares: ângulo (mesma referência do feixe) e distância do centro
const blips = [
  { angle: 40, distance: 30, size: 3, alert: false },
  { angle: 125, distance: 46, size: 2.5, alert: false },
  { angle: 205, distance: 24, size: 2.5, alert: true },
  { angle: 300, distance: 42, size: 3, alert: false },
]

// Atraso negativo: a animação do ponto começa já na fase certa em relação ao ponteiro
function delay(angle: number) {
  const passesAt = (((angle - BEAM_EDGE + 360) % 360) / 360) * PERIOD
  return passesAt - PERIOD
}

function Radar() {
  return (
    <svg className="radar" viewBox="0 0 120 120" aria-hidden="true" focusable="false">
      <circle className="radar__ring" cx="60" cy="60" r="56" />
      <circle className="radar__ring radar__ring--dim" cx="60" cy="60" r="38" />
      <circle className="radar__ring radar__ring--dim" cx="60" cy="60" r="20" />
      <path className="radar__ring radar__ring--dim" d="M60 4 V116 M4 60 H116" />
      <g className="radar__sweep" style={{ animationDuration: `${PERIOD}s` }}>
        <path className="radar__beam" d="M60 60 L60 4 A56 56 0 0 1 99.6 20.4 Z" />
      </g>
      {blips.map(({ angle, distance, size, alert }) => (
        <circle
          key={angle}
          className={alert ? 'radar__blip radar__blip--alert' : 'radar__blip'}
          cx={60 + distance * Math.sin((angle * Math.PI) / 180)}
          cy={60 - distance * Math.cos((angle * Math.PI) / 180)}
          r={size}
          data-angle={angle}
          style={{ animationDuration: `${PERIOD}s`, animationDelay: `${delay(angle)}s` }}
        />
      ))}
    </svg>
  )
}

export default Radar
