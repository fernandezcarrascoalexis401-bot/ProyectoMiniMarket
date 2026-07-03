import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [],
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.css'
})
export class FooterComponent {
  public autor: any={
    nombre: 'Jeyner Jahir',
    apellidos: 'Fernandez Carrasco',
    anio: new Date().getFullYear()
  }
}
