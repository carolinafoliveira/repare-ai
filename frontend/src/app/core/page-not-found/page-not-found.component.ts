// Define a tela usada quando o roteador não encontra o endereço.
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

// Os metadados ligam este componente à página e a seus estilos próprios.
@Component({
  selector: 'app-page-not-found',
  imports: [
    RouterLink
  ],
  templateUrl: './page-not-found.component.html',
  styleUrl: './page-not-found.component.css'
})
export class PageNotFoundComponent {}
