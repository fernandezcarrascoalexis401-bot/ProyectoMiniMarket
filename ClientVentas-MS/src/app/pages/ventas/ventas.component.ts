import { CommonModule } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { QRCodeModule } from 'angularx-qrcode';
import Swal from 'sweetalert2';
import { ItemCarrito, VentaRequestDTO } from '../../interfaces/venta';
import { ProductoService } from '../../services/producto-ventas.service';
import { ClienteService } from '../../services/cliente.service';
import { AuthService } from '../../services/auth.service';
import { ClienteDTO } from '../../interfaces/cliente';
import { ProductoDTO } from '../../interfaces/producto-ventas';
import { VentaService } from '../../services/venta.service';

interface ProductoCatalogo extends ProductoDTO {
  stockDisponible: number;
}

@Component({
  selector: 'app-ventas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, QRCodeModule],
  templateUrl: './ventas.component.html',
  styleUrls: ['./ventas.component.css']
})
export class VentasComponent implements OnInit {
  // Inyecciones
  private readonly fb = inject(FormBuilder);
  private readonly ventaService = inject(VentaService);
  private readonly productoService = inject(ProductoService);
  private readonly clienteService = inject(ClienteService);
  private readonly authService = inject(AuthService);

  // Estado del carrito
  readonly carrito = signal<ItemCarrito[]>([]);
  readonly procesando = signal(false);
  readonly buscandoProducto = signal(false);

  // Catálogo
  readonly catalogo = signal<ProductoCatalogo[]>([]);
  readonly cargandoCatalogo = signal(false);
  readonly filtroNombre = signal('');

  // Catálogo filtrado por nombre/código
  readonly catalogoFiltrado = computed(() => {
    const q = this.filtroNombre().trim().toLowerCase();
    if (q.length === 0) {
      return this.catalogo();
    }
    return this.catalogo().filter(p =>
      p.nombre.toLowerCase().includes(q) ||
      p.codigoBarras?.toLowerCase().includes(q)
    );
  });

  // Cliente
  readonly clienteEncontrado = signal<ClienteDTO | null>(null);
  readonly buscandoCliente = signal(false);

  // Totales
  readonly total = computed(() =>
    this.carrito().reduce((acc, item) => acc + item.subtotal, 0)
  );
  readonly totalItems = computed(() =>
    this.carrito().reduce((acc, item) => acc + item.cantidad, 0)
  );

  // Formularios
  formBusqueda: FormGroup = this.fb.group({
    codigoBarras: ['', Validators.required],
  });
  formCliente: FormGroup = this.fb.group({
    dni: ['', [Validators.pattern(/^\d{8}$/)]],
  });
  formVenta: FormGroup = this.fb.group({
    metodoPago: ['EFECTIVO', Validators.required],
    codigoValidacion: [''],
  });

  // Método de pago seleccionado
  readonly metodoPagoSeleccionado = signal<string>('EFECTIVO');

  // URL de Yape (para generar QR)
  readonly urlYape = computed(() => {
    const monto = this.total();
    if (monto <= 0) {
      return '';
    }
    const baseUrl = window.location.origin;
    return `${baseUrl}/pago-yape?monto=${monto.toFixed(2)}`;
  });

  // =========================================================================
  // Ciclo de vida
  // =========================================================================
  ngOnInit(): void {
    this.cargarCatalogo();
    this.formVenta.get('metodoPago')?.valueChanges.subscribe(val => {
      this.metodoPagoSeleccionado.set(val);
    });
  }

  // =========================================================================
  // CATÁLOGO
  // =========================================================================
  cargarCatalogo(): void {
    this.cargandoCatalogo.set(true);
    this.productoService.listarActivos().subscribe({
      next: (productos) => {
        this.productoService.listarTodoElStock().subscribe({
          next: (stocks) => {
            // Combinar productos con su stock disponible
            const combinados: ProductoCatalogo[] = productos.map(p => {
              const stockDelProducto = stocks.find(s => s.producto?.id === p.id);
              const stockDisponible = stockDelProducto?.cantidad ?? 0;
              return { ...p, stockDisponible };
            });
            this.catalogo.set(combinados);
            this.cargandoCatalogo.set(false);
          },
          error: () => {
            // Si falla el stock, asignar 0
            const sinStock = productos.map(p => ({ ...p, stockDisponible: 0 }));
            this.catalogo.set(sinStock);
            this.cargandoCatalogo.set(false);
          },
        });
      },
      error: () => {
        this.cargandoCatalogo.set(false);
        Swal.fire({ icon: 'error', title: 'No se pudo cargar el catálogo de productos' });
      },
    });
  }

  // Filtro por nombre
  setFiltroNombre(valor: string): void {
    this.filtroNombre.set(valor);
  }

  // =========================================================================
  // AGREGAR DESDE CATÁLOGO
  // =========================================================================
  agregarDesdeCatalogo(producto: ProductoCatalogo): void {
    if (producto.stockDisponible <= 0) {
      Swal.fire({ icon: 'warning', title: 'Sin stock', text: producto.nombre });
      return;
    }
    this.#agregarAlCarrito(producto.id, producto.nombre, producto.precioVenta, producto.stockDisponible);
  }

  // =========================================================================
  // BUSCAR PRODUCTO POR CÓDIGO DE BARRAS
  // =========================================================================
  buscarProducto(): void {
    if (this.formBusqueda.invalid) {
      return;
    }
    const codigo = this.formBusqueda.value.codigoBarras.trim();
    if (!codigo) {
      return;
    }

    this.buscandoProducto.set(true);
    this.productoService.buscarPorCodigoBarras(codigo).subscribe({
      next: (producto) => {
        // Verificar que el producto esté activo
        if (!producto.activo) {
          this.buscandoProducto.set(false);
          Swal.fire({ icon: 'warning', title: 'Producto inactivo', text: producto.nombre });
          return;
        }
        // Obtener stock
        this.productoService.obtenerStock(producto.id).subscribe({
          next: (stock) => {
            this.buscandoProducto.set(false);
            if (!stock || stock.cantidad <= 0) {
              Swal.fire({ icon: 'warning', title: 'Sin stock', text: producto.nombre });
              return;
            }
            this.#agregarAlCarrito(producto.id, producto.nombre, producto.precioVenta, stock.cantidad);
            this.formBusqueda.reset();
          },
          error: () => {
            this.buscandoProducto.set(false);
            Swal.fire({ icon: 'error', title: 'Error al verificar stock' });
          },
        });
      },
      error: () => {
        this.buscandoProducto.set(false);
        Swal.fire({ icon: 'error', title: 'Producto no encontrado', text: `No existe ningún producto con el código ${codigo}` });
      },
    });
  }

  // =========================================================================
  // CARRITO (CRUD)
  // =========================================================================
  #agregarAlCarrito(idProducto: number, nombre: string, precioVenta: number, stockDisponible: number): void {
    const actual = this.carrito();
    const idx = actual.findIndex(i => i.idProducto === idProducto);

    if (idx >= 0) {
      // Ya existe: incrementar cantidad
      const nuevaCantidad = actual[idx].cantidad + 1;
      if (nuevaCantidad > stockDisponible) {
        Swal.fire({ icon: 'warning', title: 'Stock insuficiente', text: `Solo hay ${stockDisponible} unidades disponibles de "${nombre}".` });
        return;
      }
      const actualizado = [...actual];
      actualizado[idx] = {
        ...actualizado[idx],
        cantidad: nuevaCantidad,
        subtotal: nuevaCantidad * actualizado[idx].precioUnitario,
      };
      this.carrito.set(actualizado);
    } else {
      // Nuevo producto
      const nuevoItem: ItemCarrito = {
        idProducto,
        nombreProducto: nombre,
        cantidad: 1,
        precioUnitario: precioVenta,
        subtotal: precioVenta,
        stockDisponible,
      };
      this.carrito.set([...actual, nuevoItem]);
    }
  }

  incrementarCantidad(index: number): void {
    const actual = [...this.carrito()];
    const item = actual[index];
    const nuevaCantidad = item.cantidad + 1;
    if (nuevaCantidad > item.stockDisponible) {
      Swal.fire({ icon: 'warning', title: 'Stock insuficiente', text: `Máximo disponible: ${item.stockDisponible} unidades.` });
      return;
    }
    item.cantidad = nuevaCantidad;
    item.subtotal = item.cantidad * item.precioUnitario;
    this.carrito.set(actual);
  }

  decrementarCantidad(index: number): void {
    const actual = [...this.carrito()];
    const item = actual[index];
    if (item.cantidad <= 1) {
      this.quitarDelCarrito(index);
      return;
    }
    item.cantidad -= 1;
    item.subtotal = item.cantidad * item.precioUnitario;
    this.carrito.set(actual);
  }

  quitarDelCarrito(index: number): void {
    this.carrito.set(this.carrito().filter((_, i) => i !== index));
  }

  limpiarCarrito(): void {
    this.carrito.set([]);
    this.clienteEncontrado.set(null);
    this.formCliente.reset();
    this.formVenta.reset({ metodoPago: 'EFECTIVO' });
    this.formVenta.patchValue({ codigoValidacion: '' });
    this.metodoPagoSeleccionado.set('EFECTIVO');
  }

  // =========================================================================
  // CLIENTE (búsqueda y creación)
  // =========================================================================
  buscarCliente(): void {
    const dni = this.formCliente.value.dni?.trim();
    if (!dni || dni.length !== 8) {
      Swal.fire({ icon: 'warning', title: 'DNI inválido', text: 'Debe tener 8 dígitos.' });
      return;
    }

    this.buscandoCliente.set(true);
    this.clienteService.buscarPorDni(dni).subscribe({
      next: (cliente) => {
        this.buscandoCliente.set(false);
        this.clienteEncontrado.set(cliente);
        Swal.fire({
          icon: 'success',
          title: 'Cliente encontrado',
          text: `${cliente.nombres} ${cliente.apellidos}`,
          timer: 1200,
          showConfirmButton: false,
        });
      },
      error: () => {
        this.buscandoCliente.set(false);
        // Si no existe, ofrecer crear uno nuevo
        this.#promptCrearClienteNuevo(dni);
      },
    });
  }

  agregarClienteManual(): void {
    this.#promptCrearClienteNuevo('');
  }

  // Diálogo para crear cliente desde cero
  #promptCrearClienteNuevo(dniSugerido: string): void {
    Swal.fire({
      title: 'Nuevo cliente',
      html: `
        <input id="swal-dni" class="swal2-input" placeholder="DNI (8 dígitos)" maxlength="8" value="${dniSugerido}">
        <input id="swal-nombres" class="swal2-input" placeholder="Nombres" required>
        <input id="swal-apellidos" class="swal2-input" placeholder="Apellidos" required>
        <input id="swal-correo" class="swal2-input" placeholder="Correo electrónico">
        <input id="swal-telefono" class="swal2-input" placeholder="Teléfono">
      `,
      focusConfirm: false,
      showCancelButton: true,
      confirmButtonText: 'Crear cliente',
      cancelButtonText: 'Cancelar',
      preConfirm: () => {
        const dni = (document.getElementById('swal-dni') as HTMLInputElement).value.trim();
        const nombres = (document.getElementById('swal-nombres') as HTMLInputElement).value.trim();
        const apellidos = (document.getElementById('swal-apellidos') as HTMLInputElement).value.trim();
        const correo = (document.getElementById('swal-correo') as HTMLInputElement).value.trim();
        const telefono = (document.getElementById('swal-telefono') as HTMLInputElement).value.trim();

        if (!dni || dni.length !== 8 || !/^\d{8}$/.test(dni)) {
          Swal.showValidationMessage('El DNI debe tener 8 dígitos');
          return false;
        }
        if (!nombres || !apellidos) {
          Swal.showValidationMessage('Nombres y apellidos son requeridos');
          return false;
        }
        return { dni, nombres, apellidos, correo, telefono };
      }
    }).then(result => {
      if (result.isConfirmed && result.value) {
        const nuevoCliente: ClienteDTO = {
          dni: result.value.dni,
          nombres: result.value.nombres,
          apellidos: result.value.apellidos,
          correo: result.value.correo || '',
          telefono: result.value.telefono || ''
        };
        this.#crearClienteYSeleccionar(nuevoCliente);
      }
    });
  }

  // Llamada al servicio para crear cliente y seleccionarlo automáticamente
  #crearClienteYSeleccionar(cliente: ClienteDTO): void {
    this.buscandoCliente.set(true);
    this.clienteService.crear(cliente).subscribe({
      next: (clienteCreado) => {
        this.buscandoCliente.set(false);
        this.clienteEncontrado.set(clienteCreado);
        Swal.fire({
          icon: 'success',
          title: 'Cliente creado',
          text: `${clienteCreado.nombres} ${clienteCreado.apellidos}`,
          timer: 1500,
          showConfirmButton: false
        });
      },
      error: () => {
        this.buscandoCliente.set(false);
        Swal.fire({ icon: 'error', title: 'Error', text: 'No se pudo crear el cliente.' });
      }
    });
  }

  quitarCliente(): void {
    this.clienteEncontrado.set(null);
    this.formCliente.reset();
  }

  // =========================================================================
  // CONFIRMAR Y PROCESAR VENTA (flujo principal)
  // =========================================================================
  confirmarVenta(): void {
    // Validar carrito no vacío
    if (this.carrito().length === 0) {
      Swal.fire({ icon: 'warning', title: 'Carrito vacío', text: 'Agrega al menos un producto.' });
      return;
    }
    if (this.formVenta.invalid) {
      this.formVenta.markAllAsTouched();
      return;
    }

    const idUsuarioVendedor = this.authService.usuario()?.id;
    if (!idUsuarioVendedor) {
      Swal.fire({ icon: 'error', title: 'Sesión inválida', text: 'Vuelve a iniciar sesión.' });
      return;
    }

    // Si hay cliente encontrado, usar ese
    if (this.clienteEncontrado()) {
      this.#ejecutarConfirmacion(this.clienteEncontrado()!.id!, null, idUsuarioVendedor);
      return;
    }

    // Si no, buscar o crear cliente por defecto (DNI 00000000)
    this.clienteService.buscarPorDni('00000000').subscribe({
      next: (clienteDefecto) => {
        this.#ejecutarConfirmacion(clienteDefecto.id!, null, idUsuarioVendedor);
      },
      error: () => {
        // Si no existe el cliente por defecto, crearlo
        const nuevoCliente: ClienteDTO = {
          dni: '00000000',
          nombres: 'Cliente',
          apellidos: 'General',
          correo: 'publico.general@sistema.com',
          telefono: '000000000'
        };
        this.#ejecutarConfirmacion(null, nuevoCliente, idUsuarioVendedor);
      }
    });
  }

  #ejecutarConfirmacion(idCliente: number | null, clienteNuevo: ClienteDTO | null, idUsuarioVendedor: number): void {
    // Construir request
    const request: VentaRequestDTO = {
      idCliente,
      clienteNuevo,
      idUsuarioVendedor,
      metodoPago: this.formVenta.value.metodoPago,
      codigoValidacion: this.formVenta.value.codigoValidacion || null,
      total: this.total(),
      detalles: this.carrito().map(item => ({
        idProducto: item.idProducto,
        cantidad: item.cantidad,
        precioUnitario: item.precioUnitario,
      })),
    };

    // Diálogo de confirmación
    Swal.fire({
      title: '¿Confirmar venta?',
      html: `Total: <strong>S/. ${this.total().toFixed(2)}</strong><br>${this.totalItems()} producto(s)`,
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Sí, confirmar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#0d6efd',
    }).then(result => {
      if (result.isConfirmed) {
        this.#procesarVenta(request);
      }
    });
  }

  #procesarVenta(request: VentaRequestDTO): void {
    this.procesando.set(true);
    this.ventaService.crear(request).subscribe({
      next: (venta) => {
        this.procesando.set(false);
        Swal.fire({
          icon: 'success',
          title: '¡Venta registrada!',
          html: `Venta <strong>#${venta.id}</strong><br>Total: <strong>S/. ${venta.total.toFixed(2)}</strong>`,
          confirmButtonText: 'Continuar',
        });
        this.limpiarCarrito();
        this.cargarCatalogo(); // refrescar stock
      },
      error: (err) => {
        this.procesando.set(false);
        let mensajeError = 'No se pudo procesar la venta.';
        if (err.status === 400) {
          mensajeError = 'Datos inválidos.';
        } else if (err.status === 500) {
          mensajeError = 'Error interno del servidor.';
          if (err.error?.message) {
            mensajeError += '\n' + err.error.message;
          } else if (typeof err.error === 'string') {
            mensajeError += '\n' + err.error;
          }
        }
        Swal.fire({
          icon: 'error',
          title: 'Error al registrar la venta',
          text: mensajeError,
        });
      },
    });
  }

  // =========================================================================
  // UTILIDADES (Yape)
  // =========================================================================
  copiarMonto(): void {
    navigator.clipboard.writeText(this.total().toFixed(2));
    Swal.fire({
      toast: true,
      position: 'top-end',
      timer: 1800,
      showConfirmButton: false,
      icon: 'success',
      title: 'Monto copiado'
    });
  }

  confirmarPagoYape(): void {
    const operacion = 'YP' + Math.floor(10000000 + Math.random() * 90000000);
    this.formVenta.patchValue({ codigoValidacion: operacion });
    Swal.fire({
      icon: 'success',
      title: 'Pago confirmado',
      html: `
        <h3 class="text-success">S/. ${this.total().toFixed(2)}</h3>
        <hr>
        <p>Operación</p>
        <h4>${operacion}</h4>
      `
    });
  }
}