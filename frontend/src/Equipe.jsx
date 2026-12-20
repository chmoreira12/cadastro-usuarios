import React, { useEffect, useState } from 'react'
import { api } from './api'

import Formulario from './Formulario'

// A lista vem filtrada pelo servidor de acordo com quem está autenticado.
export default function Equipe({ login, perfis }) {
  // null fecha o formulário. Um objeto vazio inicia um cadastro.
  const [alvo, setAlvo] = useState(null)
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

  async function excluir(pessoa) {
    // A operação é definitiva. O e-mail ajuda a conferir qual conta será removida.
    if (!window.confirm('Excluir a conta de ' + pessoa.email + '?')) return
    try {
      await api(login, '/usuarios/' + pessoa.id, 'DELETE')
      carregar()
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
    {alvo
      ? <Formulario alvo={alvo} login={login} perfis={perfis}
          fechar={() => setAlvo(null)} recarregar={carregar} />
      : <button onClick={() => setAlvo({})}>Nova conta</button>}
    {!lista && !erro && <p>Carregando…</p>}
    {lista?.length === 0 && <p>Nenhuma conta para gerenciar.</p>}
    {/* O ID permanece estável mesmo quando o nome muda. */}
    {lista?.map(pessoa => <article key={pessoa.id}>
      <div>
        <strong>{pessoa.nome}</strong>
        <span>{pessoa.email}</span>
      </div>
      <small>{pessoa.perfil}</small>
      <div className="acoes">
        <button className="secundario" disabled={!!alvo} onClick={() => setAlvo(pessoa)}>Editar</button>
        <button className="perigo" disabled={!!alvo} onClick={() => excluir(pessoa)}>Excluir</button>
      </div>
    </article>)}
  </section>
}
