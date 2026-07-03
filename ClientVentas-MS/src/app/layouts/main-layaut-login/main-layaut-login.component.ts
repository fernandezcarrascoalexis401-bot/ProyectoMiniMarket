import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HeaderloginComponent } from '../../headerlogin/headerlogin.component';

@Component({
  selector: 'app-main-layaut-login',
  standalone: true,
  imports: [RouterOutlet, HeaderloginComponent],
  templateUrl: './main-layaut-login.component.html',
  styleUrl: './main-layaut-login.component.css'
})
export class MainLayautLoginComponent {

}
