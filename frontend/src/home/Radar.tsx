// Radar decorativo; o ponteiro só gira para quem não pediu menos movimento
function Radar() {
  return (
    <svg className="radar" viewBox="0 0 120 120" aria-hidden="true" focusable="false">
      <circle className="radar__ring" cx="60" cy="60" r="56" />
      <circle className="radar__ring radar__ring--dim" cx="60" cy="60" r="38" />
      <circle className="radar__ring radar__ring--dim" cx="60" cy="60" r="20" />
      <path className="radar__ring radar__ring--dim" d="M60 4 V116 M4 60 H116" />
      <g className="radar__sweep">
        <path className="radar__beam" d="M60 60 L60 4 A56 56 0 0 1 99.6 20.4 Z" />
      </g>
      <circle className="radar__blip" cx="84" cy="38" r="3" />
      <circle className="radar__blip" cx="40" cy="80" r="2.5" />
    </svg>
  )
}

export default Radar
