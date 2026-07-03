import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-pago-yape',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './pago-yape.component.html',
  styleUrl: './pago-yape.component.css'
})
export class PagoYapeComponent implements OnInit {
  monto: number = 0;
  numeroYape: string = '982 670 051';
  nombreVendedor: string = 'Alexis Medina';

  constructor(private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    // Leer el monto desde la URL
    this.route.queryParams.subscribe(params => {
      const montoParam = params['monto'];
      if (montoParam) {
        this.monto = parseFloat(montoParam);
      }
    });
  }

  realizarPago(): void {
    // Generar número de operación aleatorio (8 dígitos)
    const operacion = 'YP' + Math.floor(10000000 + Math.random() * 90000000).toString();

    Swal.fire({
      icon: 'success',
      title: '¡Pago exitoso!',
      html: `
        <p style="font-size:1.1rem;">Operación:</p>
        <p style="font-size:1.8rem; font-weight:bold; color:#28a745;">${operacion}</p>
        <p style="font-size:0.9rem; color:#6c757d; margin-top:1rem;">El pago se ha completado correctamente.</p>
      `,
      confirmButtonText: 'Aceptar',
      confirmButtonColor: '#6f42c1',
    }).then(() => {
      // Redirigir de vuelta a la página de ventas con el número de operación
      this.router.navigate(['/punto-venta/nueva-venta'], {
        queryParams: { codigoValidacion: operacion }
      });
    });
  }
}
