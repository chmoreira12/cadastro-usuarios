// Estas opções orientam a tela. A autorização efetiva continua no Spring.
export function perfisPermitidos(perfil) {
  if (perfil === 'ADMIN') return ['USUARIO', 'GERENTE']
  if (perfil === 'GERENTE') return ['USUARIO']
  return []
}
