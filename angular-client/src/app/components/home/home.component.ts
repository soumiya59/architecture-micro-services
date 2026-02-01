import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink],
  template: `
    <h2>Gestion des factures</h2>
    <p>Application microservices : clients, produits et factures.</p>
    <ul>
      <li><a routerLink="/customers">Voir les clients</a></li>
      <li><a routerLink="/products">Voir les produits</a></li>
      <li><a routerLink="/bills">Voir les factures</a></li>
      <li><a routerLink="/bills/new">Créer une facture</a></li>
    </ul>
  `,
  styles: [`ul { list-style: none; padding: 0; } li { margin: 0.5rem 0; } a { color: #e94560; }`]
})
export class HomeComponent {}
