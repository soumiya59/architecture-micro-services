import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Customer } from '../models/customer';
import { Product } from '../models/product';
import { Invoice, CreateInvoiceRequest } from '../models/invoice';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private base = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getCustomers(): Observable<Customer[]> {
    return this.http.get<{ _embedded?: { customers?: Customer[] } }>(`${this.base}/customers`).pipe(
      map(r => r._embedded?.customers ?? [])
    );
  }

  getCustomer(id: number): Observable<Customer> {
    return this.http.get<Customer>(`${this.base}/customers/${id}`);
  }

  getProducts(): Observable<Product[]> {
    return this.http.get<{ _embedded?: { products?: Product[] } }>(`${this.base}/products`).pipe(
      map(r => r._embedded?.products ?? [])
    );
  }

  getProduct(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.base}/products/${id}`);
  }

  getBills(): Observable<Invoice[]> {
    return this.http.get<Invoice[]>(`${this.base}/bills`);
  }

  getBill(id: number): Observable<Invoice> {
    return this.http.get<Invoice>(`${this.base}/bills/${id}`);
  }

  createBill(request: CreateInvoiceRequest): Observable<Invoice> {
    return this.http.post<Invoice>(`${this.base}/bills`, request);
  }
}
