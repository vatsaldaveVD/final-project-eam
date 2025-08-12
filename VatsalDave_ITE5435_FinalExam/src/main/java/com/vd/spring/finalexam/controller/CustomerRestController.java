package com.vd.spring.finalexam.controller;

import com.vd.spring.finalexam.model.Customer;
import com.vd.spring.finalexam.repository.CustomerRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

    private final CustomerRepository customerRepo;

    public CustomerRestController(CustomerRepository customerRepo) {
        this.customerRepo = customerRepo;
    }

    @GetMapping
    public List<Customer> all() {
        return customerRepo.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createCustomer(@Valid @RequestBody Customer customer) {
        Customer saved = customerRepo.save(customer);
        return ResponseEntity.ok(saved);
    }
}
