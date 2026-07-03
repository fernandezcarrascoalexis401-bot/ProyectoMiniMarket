// Desarrollo local: ng serve usa el proxy (proxy.config.json)
// Las URLs son relativas, el proxy las redirige a localhost:puerto
export const environment = {
  production: false,
  apiUrl: ''   // vacío → las rutas /venta/... /ms-auth/... usan el proxy
};
