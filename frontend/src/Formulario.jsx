import React, { useState } from 'react'
import { api } from './api'

// FormData usa o atributo name de cada campo para montar o objeto enviado.
export default function Formulario({ alvo, login, perfis, fechar, recarregar }) {
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)

  async function salvar(evento) {
    evento.preventDefault()
    const dados = Object.fromEntries(new FormData(evento.currentTarget))
    setSalvando(true)
    try {
      // O ID diferencia o PUT de uma conta existente do POST de criação.
      if (alvo.id) await api(login, '/usuarios/' + alvo.id, 'PUT', dados)
      else await api(login, '/usuarios', 'POST', dados)
      fechar()
      recarregar()
    } catch (e) {
      // Mantemos os dados digitados para que a pessoa corrija o problema.
      setErro(e.message)
      setSalvando(false)
    }
  }

  return <form onSubmit={salvar}>
    <h3>{alvo.id ? 'Editar conta' : 'Nova conta'}</h3>
    <label>Nome<input name="nome" defaultValue={alvo.nome} maxLength={100} required /></label>
    <label>E-mail<input name="email" defaultValue={alvo.email} type="email" maxLength={255} required /></label>
    {/* O PUT aceita apenas nome e e-mail. Campos ausentes ficam fora do FormData. */}
    {!alvo.id && <>
      <label>Senha<input name="senha" type="password" autoComplete="new-password"
        minLength={8} maxLength={72} required /></label>
      <label>Perfil
        <select name="perfil">
          {perfis.map(perfil => <option key={perfil}>{perfil}</option>)}
        </select>
      </label>
    </>}
    {erro && <p role="alert">{erro}</p>}
    <div className="acoes">
      <button disabled={salvando}>Salvar</button>
      <button disabled={salvando} type="button" className="secundario" onClick={fechar}>Cancelar</button>
    </div>
  </form>
}
