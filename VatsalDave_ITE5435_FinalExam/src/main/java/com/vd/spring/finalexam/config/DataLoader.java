package com.vd.spring.finalexam.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vd.spring.finalexam.model.Ticket;
import com.vd.spring.finalexam.repository.TicketRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.util.List;

@Component
public class DataLoader {

    private final TicketRepository ticketRepo;
    private final ObjectMapper objectMapper;

    public DataLoader(TicketRepository ticketRepo, ObjectMapper objectMapper) {
        this.ticketRepo = ticketRepo;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void loadTickets() {
        if (ticketRepo.count() > 0) return; // don't duplicate
        try {
            ClassPathResource resource = new ClassPathResource("static/sample-tickets.json");
            List<Ticket> tickets = objectMapper.readValue(resource.getInputStream(),
                    new TypeReference<List<Ticket>>() {});
            ticketRepo.saveAll(tickets);
            System.out.println("Loaded sample tickets: " + tickets.size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
