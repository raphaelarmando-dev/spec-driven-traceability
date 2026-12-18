import { useEffect, useState } from 'react'
import TraceView from './graph/TraceView.tsx'
import Home from './home/Home.tsx'
import { LanguageContext, saveLanguage, savedLanguage, type Language } from './i18n.ts'

// Duas telas, trocadas por estado; uma biblioteca de rotas só entra quando houver mais telas
function App() {
  const [screen, setScreen] = useState<'home' | 'graph'>('home')
  const [language, setLanguage] = useState<Language>(savedLanguage)

  useEffect(() => saveLanguage(language), [language])

  const toggle = () => setLanguage((current) => (current === 'en' ? 'pt' : 'en'))

  return (
    <LanguageContext value={{ language, toggle }}>
      {screen === 'graph' ? (
        <TraceView onBack={() => setScreen('home')} />
      ) : (
        <Home onOpenGraph={() => setScreen('graph')} />
      )}
    </LanguageContext>
  )
}

export default App
