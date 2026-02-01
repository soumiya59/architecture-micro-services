import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api.service';
import { Product } from '../../models/product';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h2>Produits</h2>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Id</th>
            <th>Nom</th>
            <th>Description</th>
            <th>Prix</th>
            <th>Quantité</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let p of products">
            <td>{{ p.id }}</td>
            <td>{{ p.name }}</td>
            <td>{{ p.description || '-' }}</td>
            <td>{{ p.price | number:'1.2-2' }} DH</td>
            <td>{{ p.quantity ?? '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <p *ngIf="loading">Chargement...</p>
    <p *ngIf="error" class="error">{{ error }}</p>
  `,
  styles: [`
    .table-wrap { overflow-x: auto; }
    table { width: 100%; border-collapse: collapse; }
    th, td { padding: 0.5rem 1rem; text-align: left; border: 1px solid #333; }
    th { background: #1a1a2e; color: #e94560; }
    .error { color: #e94560; }
  `]
})
export class ProductListComponent implements OnInit {
  products: Product[] = [];
  loading = false;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit() {
    this.loading = true;
    this.api.getProducts().subscribe({
      next: data => {
        this.products = data;
        this.loading = false;
      },
      error: err => {
        this.error = err.message || 'Erreur chargement produits';
        this.loading = false;
      }
    });
  }
}
