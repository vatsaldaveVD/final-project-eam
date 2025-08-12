package com.vd.spring.finalexam.repository;

import com.vd.spring.finalexam.model.FlightForm;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FlightRepository extends MongoRepository<FlightForm, String> {
}
