import { Routes } from '@angular/router';
import { CustomerListComponent } from './components/customer-list/customer-list.component';
import { ProductListComponent } from './components/product-list/product-list.component';
import { BillListComponent } from './components/bill-list/bill-list.component';
import { CreateBillComponent } from './components/create-bill/create-bill.component';
import { HomeComponent } from './components/home/home.component';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'customers', component: CustomerListComponent },
  { path: 'products', component: ProductListComponent },
  { path: 'bills', component: BillListComponent },
  { path: 'bills/new', component: CreateBillComponent }
];
