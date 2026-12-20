// O próprio Node executa estes testes, sem bibliotecas adicionais.
import test from 'node:test'
import assert from 'node:assert/strict'
import { perfisPermitidos } from '../src/permissoes.js'
import { credencial } from '../src/api.js'

test('admin pode criar dois perfis e gerente apenas um', () => {
  assert.deepEqual(perfisPermitidos('ADMIN'), ['USUARIO', 'GERENTE'])
  assert.deepEqual(perfisPermitidos('GERENTE'), ['USUARIO'])
})

test('usuário comum e perfil desconhecido não recebem ações', () => {
  assert.deepEqual(perfisPermitidos('USUARIO'), [])
  assert.deepEqual(perfisPermitidos(null), [])
})

test('a senha mantém os acentos em UTF-8', () => {
  // Simula a decodificação do cabeçalho recebido pela API.
  const valor = credencial('ana@example.com', 'ação1234').slice(6)
  assert.equal(Buffer.from(valor, 'base64').toString(), 'ana@example.com:ação1234')
})
