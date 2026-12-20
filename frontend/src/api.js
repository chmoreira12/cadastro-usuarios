// HTTP Basic usa Base64. TextEncoder preserva acentos em UTF-8.
export function credencial(email, senha) {
  const bytes = new TextEncoder().encode(email + ':' + senha)
  return 'Basic ' + btoa(String.fromCharCode(...bytes))
}

// Cada chamada envia a credencial que está na memória do React.
export async function api(login, caminho, metodo = 'GET', dados) {
  // O cabeçalho identifica a chamada AJAX e evita a janela nativa de login.
  const headers = { Authorization: login, 'X-Requested-With': 'XMLHttpRequest' }
  if (metodo !== 'GET') {
    // O Spring entrega esse cookie no GET inicial. A escrita exige o mesmo token.
    const cookie = document.cookie.split('; ').find(item => item.startsWith('XSRF-TOKEN='))
    headers['X-XSRF-TOKEN'] = cookie?.split('=')[1] ?? ''
    if (dados) headers['Content-Type'] = 'application/json'
  }

  const resposta = await fetch('/api' + caminho, {
    method: metodo, headers, body: JSON.stringify(dados),
  })

  // Mostramos mensagens simples sem expor detalhes internos do servidor.
  const erros = {
    400: 'Confira os campos e o tamanho da senha.',
    401: 'E-mail ou senha inválidos.',
    403: 'Operação negada. Confira o perfil ou entre novamente.',
    404: 'Conta não encontrada.',
    409: 'Este e-mail já está em uso.',
  }
  if (!resposta.ok) throw new Error(erros[resposta.status] ?? 'Confira se a API está ligada.')
  // O DELETE bem-sucedido devolve 204 e não tem JSON para ler.
  if (resposta.status !== 204) return resposta.json()
}
