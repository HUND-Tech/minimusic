// En desarrollo (ng serve) las peticiones a /api se reenvian al backend Spring Boot.
// Cambia el destino con la variable API_TARGET, por ejemplo: $env:API_TARGET="http://localhost:8081"
export default {
  '/api': {
    target: process.env.API_TARGET ?? 'http://localhost:8080',
    secure: false,
    changeOrigin: true,
    // Para el backend la peticion viene del propio proxy (mismo origen), asi que no aplica CORS
    configure: (proxy) => {
      proxy.on('proxyReq', (req) => req.removeHeader('origin'));
    },
  },
};
