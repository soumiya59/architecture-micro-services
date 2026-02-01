import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api.service';
import { Invoice } from '../../models/invoice';

@Component({
  selector: 'app-bill-list',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h2>Factures</h2>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Id</th>
            <th>Date</th>
            <th>Client</th>
            <th>Montant total</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let b of bills">
            <td>{{ b.id }}</td>
            <td>{{ b.date | date:'short' }}</td>
            <td>{{ b.customer?.name ?? 'N/A' }}</td>
            <td>{{ b.totalAmount | number:'1.2-2' }} DH</td>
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
export class BillListComponent implements OnInit {
  bills: Invoice[] = [];
  loading = false;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit() {
    this.loading = true;
    this.api.getBills().subscribe({
      next: data => {
        this.bills = data;
        this.loading = false;
      },
      error: err => {
        this.error = err.message || 'Erreur chargement factures';
        this.loading = false;
      }
    });
  }
}
