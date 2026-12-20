import React from 'react'
import { createRoot } from 'react-dom/client'

import Login from './Login'

// Atualizar a página ou sair descarta a credencial da memória.
function App() {
  const [sessao, setSessao] = React.useState(null)
  if (!sessao) return <Login aoEntrar={setSessao} />

  const { conta, login } = sessao
  return <main>
    <header>
      <div>
        <small>{conta.perfil}</small>
        <h1>{conta.nome}</h1>
        <span>{conta.email}</span>
      </div>
      <button className="secundario" onClick={() => setSessao(null)}>Sair</button>
    </header>
  </main>
}

// Uma raiz conecta a árvore de componentes à página HTML.
createRoot(document.getElementById('root')).render(<App />)
