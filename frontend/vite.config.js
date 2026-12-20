// A página e a API compartilham a origem no navegador, inclusive o cookie CSRF.
export default {
  server: {
    host: '127.0.0.1',
    port: 5173,
    strictPort: true,
    proxy: {
      // Repassamos à API apenas as chamadas cujo caminho começa com /api.
      '/api': { target: 'http://127.0.0.1:8080', changeOrigin: true },
    },
  },
}
