package com.vd.spring.finalexam.repository;

import com.vd.spring.finalexam.model.Ticket;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TicketRepository extends MongoRepository<Ticket, String> {
}
