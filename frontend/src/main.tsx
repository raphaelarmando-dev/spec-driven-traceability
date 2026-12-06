import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
// Fonte do logotipo, empacotada no app (funciona offline)
import '@fontsource/audiowide/latin-400.css'
import './index.css'
import App from './App.tsx'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
