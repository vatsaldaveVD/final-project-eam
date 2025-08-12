package com.vd.spring.finalexam.controller;

import com.vd.spring.finalexam.model.Reservation;
import com.vd.spring.finalexam.model.Ticket;
import com.vd.spring.finalexam.model.Customer;
import com.vd.spring.finalexam.repository.ReservationRepository;
import com.vd.spring.finalexam.repository.TicketRepository;
import com.vd.spring.finalexam.repository.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;

@RestController
@RequestMapping("/api/reservations")
public class ReservationRestController {

    private final ReservationRepository reservationRepo;
    private final TicketRepository ticketRepo;
    private final CustomerRepository customerRepo;
    private final ObjectMapper objectMapper;

    public ReservationRestController(ReservationRepository reservationRepo,
                                     TicketRepository ticketRepo,
                                     CustomerRepository customerRepo,
                                     ObjectMapper objectMapper) {
        this.reservationRepo = reservationRepo;
        this.ticketRepo = ticketRepo;
        this.customerRepo = customerRepo;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    public ResponseEntity<?> createReservation(@Valid @RequestBody Reservation reservation) {
        // compute total price (simple: ticket price * passengers)
        Ticket ticket = ticketRepo.findById(reservation.getTicketId()).orElse(null);
        if (ticket == null) {
            return ResponseEntity.badRequest().body("Ticket not found: " + reservation.getTicketId());
        }
        double total = ticket.getPrice() * reservation.getPassengers();
        reservation.setTotalPrice(total);
        reservation.setStatus("BOOKED");

        // ensure customer exists or create
        Customer customer = customerRepo.findByEmail(reservation.getCustomerEmail())
                .orElseGet(() -> {
                    Customer c = new Customer();
                    c.setEmail(reservation.getCustomerEmail());
                    c.setName("Unknown");
                    return customerRepo.save(c);
                });

        Reservation saved = reservationRepo.save(reservation);

        // write JSON file to data/ folder
        try {
            File dir = new File("data");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, "reservation-" + saved.getId() + ".json");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(out, saved);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getReservation(@PathVariable String id) {
        return reservationRepo.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
