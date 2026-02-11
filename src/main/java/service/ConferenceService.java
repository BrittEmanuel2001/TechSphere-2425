package service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import domain.Event;
import domain.Topic;

public interface ConferenceService {
	
	List<Event> getFilteredEvents(Topic eventFilterTopic, String eventFilterPrice);
	public ResponseEntity<byte[]> getEventimage(@PathVariable Long id);
	public List<Event> findByDate(LocalDate localDate);
}
