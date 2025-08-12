package com.vd.spring.finalexam.controller;

import com.vd.spring.finalexam.model.Ticket;
import com.vd.spring.finalexam.repository.TicketRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketRestController {

    private final TicketRepository ticketRepo;

    public TicketRestController(TicketRepository ticketRepo) {
        this.ticketRepo = ticketRepo;
    }

    @GetMapping
    public List<Ticket> all() {
        return ticketRepo.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createTicket(@Valid @RequestBody Ticket ticket) {
        Ticket saved = ticketRepo.save(ticket);
        return ResponseEntity.ok(saved);
    }
}
