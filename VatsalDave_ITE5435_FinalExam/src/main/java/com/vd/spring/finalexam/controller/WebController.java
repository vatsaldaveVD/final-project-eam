package com.vd.spring.finalexam.controller;

import com.vd.spring.finalexam.model.Reservation;
import com.vd.spring.finalexam.model.Ticket;
import com.vd.spring.finalexam.model.Customer;
import com.vd.spring.finalexam.repository.TicketRepository;
import com.vd.spring.finalexam.repository.CustomerRepository;
import com.vd.spring.finalexam.repository.ReservationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;

@Controller
public class WebController {

    private final TicketRepository ticketRepo;
    private final CustomerRepository customerRepo;
    private final ReservationRepository reservationRepo;
    private final ObjectMapper objectMapper;

    public WebController(TicketRepository ticketRepo,
                         CustomerRepository customerRepo,
                         ReservationRepository reservationRepo,
                         ObjectMapper objectMapper) {
        this.ticketRepo = ticketRepo;
        this.customerRepo = customerRepo;
        this.reservationRepo = reservationRepo;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/reservation")
    public String getForm(Model model) {
        model.addAttribute("reservation", new Reservation());
        List<Ticket> tickets = ticketRepo.findAll();
        model.addAttribute("tickets", tickets);
        return "reservationForm";
    }

    @PostMapping("/reservation")
    public String submitForm(@Valid @ModelAttribute("reservation") Reservation reservation,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("tickets", ticketRepo.findAll());
            return "reservationForm";
        }

        // ensure customer
        customerRepo.findByEmail(reservation.getCustomerEmail()).orElseGet(() -> {
            Customer c = new Customer();
            c.setEmail(reservation.getCustomerEmail());
            c.setName("Unknown");
            return customerRepo.save(c);
        });

        // compute total and save
        ticketRepo.findById(reservation.getTicketId()).ifPresent(ticket -> {
            reservation.setTotalPrice(ticket.getPrice() * reservation.getPassengers());
        });
        reservation.setStatus("BOOKED");
        Reservation saved = reservationRepo.save(reservation);

        // write JSON file
        try {
            File dir = new File("data");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, "reservation-" + saved.getId() + ".json");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(out, saved);
        } catch (Exception e) {
            e.printStackTrace();
        }

        model.addAttribute("reservation", saved);
        return "reservationSuccess";
    }
}
