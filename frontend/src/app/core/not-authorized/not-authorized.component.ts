// Define a tela de acesso negado e habilita a navegação pelo roteador.
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

// RouterLink permite que o template direcione ao painel pelo roteador do Angular.
@Component({
  selector: 'app-not-authorized',
  imports: [RouterLink],
  templateUrl: './not-authorized.component.html',
  styleUrl: './not-authorized.component.css'
})
export class NotAuthorizedComponent {}
