// Tela inicial provisória até o grafo do M1
function App() {
  return (
    <main className="home">
      <div className="home__stroke home__stroke--top" />
      <div className="home__stroke home__stroke--bottom" />

      {/* Especificação, rastreio, verificação */}
      <p className="kanji-column" lang="ja" aria-hidden="true">
        <span>仕様</span>
        <span>追跡</span>
        <span>検証</span>
      </p>

      <section className="brand">
        <h1 className="wordmark">Noisy Boy</h1>
        <p className="katakana" lang="ja" aria-hidden="true">
          ノイジーボーイ
        </p>
        <p className="tagline">Spec-driven traceability</p>
      </section>
    </main>
  )
}

export default App
