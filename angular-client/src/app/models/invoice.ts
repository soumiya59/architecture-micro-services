import { Customer } from './customer';
import { Product } from './product';

export interface InvoiceItem {
  id?: number;
  productId: number;
  quantity: number;
  price: number;
  product?: Product;
}

export interface Invoice {
  id?: number;
  date?: string;
  customerId: number;
  customer?: Customer;
  items: InvoiceItem[];
  totalAmount?: number;
}

export interface CreateInvoiceRequest {
  customerId: number;
  items: { productId: number; quantity: number }[];
}
