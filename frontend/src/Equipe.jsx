import React, { useEffect, useState } from 'react'
import { api } from './api'

// A lista vem filtrada pelo servidor de acordo com quem está autenticado.
export default function Equipe({ login, perfis }) {
  const [lista, setLista] = useState(null)
  const [erro, setErro] = useState('')

  async function carregar() {
    setErro('')
    try {
      setLista(await api(login, '/usuarios'))
    } catch (e) {
      setErro(e.message)
    }
  }

  // Cada novo login monta este componente de novo.
  useEffect(() => { carregar() }, [login])

  return <section>
    <div className="linha">
      <h2>Contas da equipe</h2>
      <button className="secundario" onClick={carregar}>Atualizar</button>
    </div>
    {erro && <p role="alert">{erro}</p>}
    {!lista && !erro && <p>Carregando…</p>}
    {lista?.length === 0 && <p>Nenhuma conta para gerenciar.</p>}
    {/* O ID permanece estável mesmo quando o nome muda. */}
    {lista?.map(pessoa => <article key={pessoa.id}>
      <div>
        <strong>{pessoa.nome}</strong>
        <span>{pessoa.email}</span>
      </div>
      <small>{pessoa.perfil}</small>
    </article>)}
  </section>
}
