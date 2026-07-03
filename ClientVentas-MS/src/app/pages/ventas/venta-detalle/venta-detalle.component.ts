import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { VentaResponseDTO } from '../../../interfaces/venta';
import { VentaService } from '../../../services/venta.service';

@Component({
  selector: 'app-venta-detalle',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './venta-detalle.component.html',
  styleUrl: './venta-detalle.component.css'
})
export class VentaDetalleComponent implements OnInit {

  private readonly route        = inject(ActivatedRoute);
  private readonly ventaService = inject(VentaService);

  readonly venta    = signal<VentaResponseDTO | null>(null);
  readonly cargando = signal(true);
  readonly error    = signal(false);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!id) {
      this.error.set(true);
      this.cargando.set(false);
      return; 
    }

    this.ventaService.obtenerPorId(id).subscribe({
      next: (data) => {
        this.venta.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set(true);
        this.cargando.set(false);
      },
    });
  }

  gananciaTotal(): number {
    const v = this.venta();
    if (!v) return 0;
    return v.detalles.reduce((acc, d) => acc + (d.ganancia ?? 0), 0);
  }
}
