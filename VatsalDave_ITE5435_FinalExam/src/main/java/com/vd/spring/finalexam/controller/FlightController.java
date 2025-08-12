package com.vd.spring.finalexam.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vd.spring.finalexam.model.FlightForm;
import com.vd.spring.finalexam.repository.FlightRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.List;

@Controller
@RequestMapping("/flight")
public class FlightController {

    private final ObjectMapper objectMapper;
    private final FlightRepository flightRepository;
    private final RestTemplate restTemplate;

    public FlightController(ObjectMapper objectMapper, FlightRepository flightRepository) {
        this.objectMapper = objectMapper;
        this.flightRepository = flightRepository;
        this.restTemplate = new RestTemplate();
    }

    @GetMapping("/form")
    public String showForm(Model model) {
        model.addAttribute("flightForm", new FlightForm());
        return "flightForm";
    }

    @PostMapping("/submit")
    public String submitForm(@ModelAttribute FlightForm flightForm, Model model) {
        // PART A: Save to MongoDB
        FlightForm saved = flightRepository.save(flightForm);

        // PART A: Save to static JSON file
        try {
            File dir = new File("data");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, "flight-" + saved.getId() + ".json");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(out, saved);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // PART B: Consume JSON from dynamic URI
        String url = "http://localhost:8080/flight/api/" + saved.getId();
        FlightForm consumed = restTemplate.getForObject(url, FlightForm.class);

        model.addAttribute("message", "Flight saved & consumed successfully!");
        model.addAttribute("flightForm", consumed);

        return "flightSuccess";
    }

    // API endpoint for single record
    @GetMapping("/api/{id}")
    @ResponseBody
    public FlightForm getFlightJson(@PathVariable String id) {
        return flightRepository.findById(id).orElse(null);
    }

    // API endpoint for all records
    @GetMapping("/api/all")
    @ResponseBody
    public List<FlightForm> getAllFlights() {
        return flightRepository.findAll();
    }
}
