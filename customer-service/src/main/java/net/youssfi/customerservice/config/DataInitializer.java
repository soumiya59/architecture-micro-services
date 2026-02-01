package net.youssfi.customerservice.config;

import net.youssfi.customerservice.entities.Customer;
import net.youssfi.customerservice.repositories.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initCustomers(CustomerRepository customerRepository) {
        return args -> {
            Customer c1 = new Customer(); c1.setName("Ahmed Youssfi"); c1.setEmail("ahmed@email.com"); c1.setAddress("Casablanca"); c1.setPhone("0612345678"); customerRepository.save(c1);
            Customer c2 = new Customer(); c2.setName("Fatima Bennani"); c2.setEmail("fatima@email.com"); c2.setAddress("Rabat"); c2.setPhone("0698765432"); customerRepository.save(c2);
            Customer c3 = new Customer(); c3.setName("Omar Alaoui"); c3.setEmail("omar@email.com"); c3.setAddress("Marrakech"); c3.setPhone("0654321098"); customerRepository.save(c3);
        };
    }
}
