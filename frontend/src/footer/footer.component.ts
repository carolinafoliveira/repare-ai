// Define o componente reutilizado como rodapé das telas.
import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  imports: [],
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.css'
})
export class FooterComponent {

  // O ano é calculado no navegador. A string da disciplina é reutilizada pelo template.
  year = new Date().getFullYear();
  course = 'Desenvolvimento Web 2';

}