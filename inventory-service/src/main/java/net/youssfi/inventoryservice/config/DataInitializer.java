package net.youssfi.inventoryservice.config;

import net.youssfi.inventoryservice.entities.Product;
import net.youssfi.inventoryservice.repositories.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initProducts(ProductRepository productRepository) {
        return args -> {
            Product p1 = new Product(); p1.setName("Laptop"); p1.setDescription("Ordinateur portable"); p1.setPrice(5999.0); p1.setQuantity(10); productRepository.save(p1);
            Product p2 = new Product(); p2.setName("Smartphone"); p2.setDescription("Téléphone intelligent"); p2.setPrice(2999.0); p2.setQuantity(25); productRepository.save(p2);
            Product p3 = new Product(); p3.setName("Tablette"); p3.setDescription("Tablette tactile"); p3.setPrice(1999.0); p3.setQuantity(15); productRepository.save(p3);
            Product p4 = new Product(); p4.setName("Écouteurs"); p4.setDescription("Casque sans fil"); p4.setPrice(499.0); p4.setQuantity(50); productRepository.save(p4);
        };
    }
}
