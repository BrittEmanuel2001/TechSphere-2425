package service;

import org.springframework.web.multipart.MultipartFile;

import domain.Event;

public interface EventService {
	void handleEventImageUpload(MultipartFile image, Event event);
	Event updateExistingEvent(Event updatedEventData, MultipartFile image, Long eventId);
	Event addEvent(Event event);
}
