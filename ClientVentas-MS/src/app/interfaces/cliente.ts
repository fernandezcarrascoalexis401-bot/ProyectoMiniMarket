// interfaces/cliente.ts
export interface ClienteDTO {
  id?:        number;   // ← opcional ahora
  dni:        string;
  nombres:    string;
  apellidos:  string;
  correo:     string;
  telefono:   string;
}