import { Component } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <nav class="bg-blue-700 text-white px-6 py-3 flex gap-6 items-center shadow-md">
      <span class="font-bold text-lg tracking-wide">🏪 Sistema de Ventas</span>
      <a routerLink="/ventas/nueva"
         routerLinkActive="border-b-2 border-white"
         class="hover:text-blue-200 pb-0.5 transition">
        Nueva Venta
      </a>
      <a routerLink="/ventas/lista"
         routerLinkActive="border-b-2 border-white"
         class="hover:text-blue-200 pb-0.5 transition">
        Historial
      </a>
      <a routerLink="/productos"
         routerLinkActive="border-b-2 border-white"
         class="hover:text-blue-200 pb-0.5 transition">
        Productos
      </a>
    </nav>
    <main class="min-h-screen bg-gray-50">
      <router-outlet />
    </main>
  `,
})
export class App {}