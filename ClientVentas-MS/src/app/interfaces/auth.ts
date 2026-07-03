
export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username:  string;
  password:  string;
  nombres:   string;
  apellidos: string;
  idRol:     number;
}

export interface TokenRequest {
  accessToken: string;
}


export interface UsuarioResponse {
  id:        number;
  username:  string;
  nombres:   string;
  apellidos: string;
  activo:    boolean;
  rolNombre: string;
}

export interface UsuarioAdminResponse {
  id:        number;
  username:  string;
  nombres:   string;
  apellidos: string;
}

export interface TokenResponse {
  accessToken: string;
  usuario:     UsuarioResponse;
}



export interface JwtPayload {
  sub:       string;   
  id:        number;
  nombres:   string;
  apellidos: string;
  rol:       string;   
  activo:    boolean;
  iat:       number;  
  exp:       number;  
}

// ── Roles ─────────────────────────────────────────────────────────────────────

export type RolNombre = 'ADMIN' | 'SUPERVISOR' | 'VENTAS';

// ── Menú lateral ──────────────────────────────────────────────────────────────

export interface MenuItem {
  label: string;
  icon:  string;
  route: string;
  roles: RolNombre[];
} 