import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { Customer } from '../../models/customer';
import { Product } from '../../models/product';
import { CreateInvoiceRequest } from '../../models/invoice';

@Component({
  selector: 'app-create-bill',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <h2>Nouvelle facture</h2>
    <form (ngSubmit)="onSubmit()" class="form">
      <div>
        <label>Client</label>
        <select [(ngModel)]="customerId" name="customerId" required>
          <option value="">-- Choisir un client --</option>
          <option *ngFor="let c of customers" [value]="c.id">{{ c.name }} ({{ c.email }})</option>
        </select>
      </div>
      <div class="items">
        <h3>Lignes de facture</h3>
        <div *ngFor="let line of lines; let i = index" class="line">
          <select [(ngModel)]="line.productId" [name]="'productId' + i" required>
            <option value="">-- Produit --</option>
            <option *ngFor="let p of products" [value]="p.id">{{ p.name }} - {{ p.price }} DH</option>
          </select>
          <input type="number" [(ngModel)]="line.quantity" [name]="'qty' + i" min="1" placeholder="Qté" required />
          <button type="button" (click)="removeLine(i)" class="btn-remove">−</button>
        </div>
        <button type="button" (click)="addLine()" class="btn-add">+ Ajouter une ligne</button>
      </div>
      <button type="submit" class="btn-submit">Créer la facture</button>
    </form>
    <p *ngIf="message" [class.error]="error">{{ message }}</p>
  `,
  styles: [`
    .form { max-width: 500px; }
    .form > div { margin-bottom: 1rem; }
    label { display: block; margin-bottom: 0.25rem; }
    select, input { padding: 0.5rem; width: 100%; box-sizing: border-box; }
    .items { margin-top: 1.5rem; }
    .line { display: flex; gap: 0.5rem; align-items: center; margin-bottom: 0.5rem; }
    .line select { flex: 2; }
    .line input { flex: 1; max-width: 80px; }
    .btn-remove, .btn-add { padding: 0.5rem 1rem; cursor: pointer; }
    .btn-submit { margin-top: 1rem; padding: 0.75rem 1.5rem; background: #e94560; color: #fff; border: none; cursor: pointer; border-radius: 6px; }
    .error { color: #e94560; }
  `]
})
export class CreateBillComponent implements OnInit {
  customers: Customer[] = [];
  products: Product[] = [];
  customerId: number | null = null;
  lines: { productId: number | null; quantity: number }[] = [{ productId: null, quantity: 1 }];
  message = '';
  error = false;

  constructor(private api: ApiService, private router: Router) {}

  ngOnInit() {
    this.api.getCustomers().subscribe(data => this.customers = data);
    this.api.getProducts().subscribe(data => this.products = data);
  }

  addLine() {
    this.lines.push({ productId: null, quantity: 1 });
  }

  removeLine(i: number) {
    this.lines.splice(i, 1);
  }

  onSubmit() {
    if (!this.customerId) {
      this.message = 'Choisissez un client';
      this.error = true;
      return;
    }
    const items = this.lines
      .filter(l => l.productId != null && l.quantity > 0)
      .map(l => ({ productId: l.productId!, quantity: l.quantity }));
    if (items.length === 0) {
      this.message = 'Ajoutez au moins une ligne avec un produit et une quantité';
      this.error = true;
      return;
    }
    const request: CreateInvoiceRequest = { customerId: this.customerId, items };
    this.api.createBill(request).subscribe({
      next: () => {
        this.message = 'Facture créée.';
        this.error = false;
        this.router.navigate(['/bills']);
      },
      error: err => {
        this.message = err.error?.message || err.message || 'Erreur création facture';
        this.error = true;
      }
    });
  }
}
