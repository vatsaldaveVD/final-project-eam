package com.vd.spring.finalexam.repository;

import com.vd.spring.finalexam.model.Reservation;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReservationRepository extends MongoRepository<Reservation, String> {
}
