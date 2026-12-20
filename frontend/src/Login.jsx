import React, { useState } from 'react'
import { api, credencial } from './api'

// O componente pai recebe a sessão somente após a validação no servidor.
export default function Login({ aoEntrar }) {
  const [erro, setErro] = useState('')
  const [aguarde, setAguarde] = useState(false)

  async function entrar(evento) {
    evento.preventDefault()
    const campos = new FormData(evento.currentTarget)
    const login = credencial(campos.get('email').trim(), campos.get('senha'))
    setAguarde(true)
    try {
      // A resposta identifica a conta e define quais controles serão exibidos.
      const conta = await api(login, '/me')
      aoEntrar({ conta, login })
    } catch (e) {
      setErro(e.message)
      setAguarde(false)
    }
  }

  return <main className="login">
    <section>
      <small>Gestão de acesso</small>
      <h1>Cadastro de usuários</h1>
      <p>Entre com a conta fornecida pelo administrador ou gerente.</p>
      <form onSubmit={entrar}>
        <label>E-mail<input name="email" type="email" autoComplete="username" required /></label>
        <label>Senha<input name="senha" type="password" autoComplete="current-password" required /></label>
        {erro && <p role="alert">{erro}</p>}
        <button disabled={aguarde}>{aguarde ? 'Entrando…' : 'Entrar'}</button>
      </form>
    </section>
  </main>
}
