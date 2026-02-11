package service;

import java.io.IOException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import domain.Event;
import exception.EventAlreadyBookedException;
import exception.EventnameAlreadyExistsOnDayException;
import repository.EventRepository;

@Service
public class EventServiceImpl implements EventService {

	@Autowired
    private EventRepository eventRepo;
	
	@Override
	public void handleEventImageUpload(MultipartFile image, Event event) {
		if (image != null && !image.isEmpty())
			try {
				event.setImage(image);
			} catch (IOException e) {
				e.printStackTrace();
			}
	}

	@Override
	public Event updateExistingEvent(Event updatedEventData, MultipartFile image, Long eventId) {
		
		Optional<Event> existingEventOpt = eventRepo.findById(eventId);
		
		if (existingEventOpt.isPresent()) {
            Event existingEvent = existingEventOpt.get();
            checkIfValid(updatedEventData, existingEvent.getId());
            
            existingEvent.setName(updatedEventData.getName());
            existingEvent.setDescription(updatedEventData.getDescription());
            existingEvent.setSpeakers(updatedEventData.getSpeakers());
            existingEvent.setLocation(updatedEventData.getLocation());
            existingEvent.setDate(updatedEventData.getDate());
            existingEvent.setTime(updatedEventData.getTime());
            existingEvent.setTopic(updatedEventData.getTopic());
            existingEvent.setPrice(updatedEventData.getPrice());
            existingEvent.setBeamercheck(updatedEventData.getBeamercheck());
            existingEvent.setBeamercode(updatedEventData.getBeamercode());

            handleEventImageUpload(image, existingEvent);
            return eventRepo.save(existingEvent);
        }
		
		return null;
	}
	
	@Override
	public Event addEvent(Event event) {
		checkIfValid(event, event.getId());
		return eventRepo.save(event);
	}

	private void checkIfValid(Event event, Long skipId) {
		
		Optional<Event> existingEvent = eventRepo.findByDateAndTimeAndLocation(
		        event.getDate(),
		        event.getTime(),
		        event.getLocation()
		    );
		
		if (existingEvent.isPresent() && existingEvent.get().getId() != skipId)
	        throw new EventAlreadyBookedException(event.getName(), event.getDate(), event.getTime(), event.getLocation());
		
		Optional<Event> eventWithSameNameAndDay = eventRepo.findByNameAndDate(
			    event.getName(),
			    event.getDate()
			);

		if (eventWithSameNameAndDay.isPresent() && eventWithSameNameAndDay.get().getId() != skipId)
			throw new EventnameAlreadyExistsOnDayException(event.getName(), event.getDate());
	}
}
