// Producción / Docker:
// nginx actúa como proxy inverso dentro del contenedor,
// redirigiendo /venta/, /ms-auth/, /cliente/, /producto/
// al gateway en http://ms-gateway:4040
// → las URLs son relativas, igual que en desarrollo con el proxy de Angular.
export const environment = {
  production: true,
  apiUrl: ''
};
