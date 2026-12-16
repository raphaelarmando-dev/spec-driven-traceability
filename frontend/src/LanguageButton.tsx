import { useContext } from 'react'
import { LanguageContext } from './i18n.ts'

// Mostra o idioma para o qual o clique leva
function LanguageButton() {
  const { language, toggle } = useContext(LanguageContext)
  return (
    <button type="button" className="terminal__button language" onClick={toggle}>
      {language === 'en' ? 'PT-BR' : 'EN'}
    </button>
  )
}

export default LanguageButton
