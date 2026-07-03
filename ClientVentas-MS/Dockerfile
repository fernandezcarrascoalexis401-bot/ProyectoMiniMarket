# ─── Stage 1: Build ───────────────────────────────────────────────────────────
FROM node:20-alpine AS builder

WORKDIR /app

# Instalar dependencias primero (capa cacheada)
COPY package.json package-lock.json ./
RUN npm ci --legacy-peer-deps

# Copiar el resto del código y compilar en modo producción
COPY . .
RUN npm run build -- --configuration=production

# ─── Stage 2: Serve con nginx ─────────────────────────────────────────────────
FROM nginx:1.27-alpine

# Eliminar config default de nginx
RUN rm /etc/nginx/conf.d/default.conf

# Copiar nuestra config personalizada
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copiar los artefactos del build
COPY --from=builder /app/dist/client-ventas-ms/browser /usr/share/nginx/html

EXPOSE 8080

CMD ["nginx", "-g", "daemon off;"]
