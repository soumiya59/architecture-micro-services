package net.youssfi.billingservice.web;

import net.youssfi.billingservice.clients.CustomerRestClient;
import net.youssfi.billingservice.clients.ProductRestClient;
import net.youssfi.billingservice.entities.Invoice;
import net.youssfi.billingservice.entities.InvoiceItem;
import net.youssfi.billingservice.model.Customer;
import net.youssfi.billingservice.model.Product;
import net.youssfi.billingservice.repositories.InvoiceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/bills")
public class InvoiceRestController {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRestClient customerRestClient;
    private final ProductRestClient productRestClient;

    public InvoiceRestController(InvoiceRepository invoiceRepository,
                                 CustomerRestClient customerRestClient,
                                 ProductRestClient productRestClient) {
        this.invoiceRepository = invoiceRepository;
        this.customerRestClient = customerRestClient;
        this.productRestClient = productRestClient;
    }

    @GetMapping
    public List<Invoice> getAllInvoices() {
        List<Invoice> invoices = invoiceRepository.findAll();
        invoices.forEach(this::enrichInvoice);
        return invoices;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getInvoiceById(@PathVariable Long id) {
        return invoiceRepository.findById(id)
                .map(invoice -> {
                    enrichInvoice(invoice);
                    return ResponseEntity.ok(invoice);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public List<Invoice> getInvoicesByCustomerId(@PathVariable Long customerId) {
        List<Invoice> invoices = invoiceRepository.findByCustomerId(customerId);
        invoices.forEach(this::enrichInvoice);
        return invoices;
    }

    @PostMapping
    public Invoice createInvoice(@RequestBody InvoiceRequest request) {
        Invoice invoice = new Invoice();
        invoice.setDate(new Date());
        invoice.setCustomerId(request.customerId());

        double total = 0;
        for (InvoiceItemRequest itemReq : request.items()) {
            Product product = productRestClient.getProductById(itemReq.productId());
            InvoiceItem item = InvoiceItem.builder()
                    .productId(itemReq.productId())
                    .quantity(itemReq.quantity())
                    .price(product.getPrice())
                    .invoice(invoice)
                    .build();
            invoice.getItems().add(item);
            total += item.getPrice() * item.getQuantity();
        }
        invoice.setTotalAmount(total);
        return invoiceRepository.save(invoice);
    }

    private void enrichInvoice(Invoice invoice) {
        try {
            Customer customer = customerRestClient.getCustomerById(invoice.getCustomerId());
            invoice.setCustomer(customer);
        } catch (Exception e) {
            invoice.setCustomer(null);
        }
        invoice.getItems().forEach(item -> {
            try {
                Product product = productRestClient.getProductById(item.getProductId());
                item.setProduct(product);
            } catch (Exception e) {
                item.setProduct(null);
            }
        });
    }

}

record InvoiceRequest(Long customerId, List<InvoiceItemRequest> items) {}
record InvoiceItemRequest(Long productId, Integer quantity) {}
