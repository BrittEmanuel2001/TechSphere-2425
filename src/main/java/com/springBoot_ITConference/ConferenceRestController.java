package com.springBoot_ITConference;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import domain.Event;
import service.ConferenceService;

@RestController
@RequestMapping(value = "/rest")
public class ConferenceRestController {

	@Autowired
	private ConferenceService conferenceService;
	
	@GetMapping(value = "/events/{date}")
    public List<Event> getAllEvents(@PathVariable String date) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate localDate = LocalDate.parse(date, formatter);
        return conferenceService.findByDate(localDate);
    }
}
