import React from 'react'
import { createRoot } from 'react-dom/client'

import { perfisPermitidos } from './permissoes'
import Login from './Login'

// Atualizar a página ou sair descarta a credencial da memória.
function App() {
  const [sessao, setSessao] = React.useState(null)
  if (!sessao) return <Login aoEntrar={setSessao} />

  const { conta, login } = sessao
  const perfis = perfisPermitidos(conta.perfil)
  return <main>
    <header>
      <div>
        <small>{conta.perfil}</small>
        <h1>{conta.nome}</h1>
        <span>{conta.email}</span>
      </div>
      <button className="secundario" onClick={() => setSessao(null)}>Sair</button>
    </header>
    {/* Usuários comuns veem somente os próprios dados. */}
    {perfis.length > 0 && <h2>Contas da equipe</h2>}
  </main>
}

// Uma raiz conecta a árvore de componentes à página HTML.
createRoot(document.getElementById('root')).render(<App />)
