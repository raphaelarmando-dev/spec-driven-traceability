import { useState } from 'react'
import TraceView from './graph/TraceView.tsx'
import Home from './home/Home.tsx'

// Duas telas, trocadas por estado; uma biblioteca de rotas só entra quando houver mais telas
function App() {
  const [screen, setScreen] = useState<'home' | 'graph'>('home')

  if (screen === 'graph') {
    return <TraceView onBack={() => setScreen('home')} />
  }
  return <Home onOpenGraph={() => setScreen('graph')} />
}

export default App
