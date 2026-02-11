package service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import domain.Event;
import domain.Topic;
import repository.EventRepository;

@Service
public class ConferenceServiceImpl implements ConferenceService {

	@Autowired
	private EventRepository eventRepo;
	
	@Override
	public List<Event> getFilteredEvents(Topic eventFilterTopic, String eventFilterPrice) {
		
		/* Set price range */
		double minPrice = 0;
	    double maxPrice = Double.MAX_VALUE;

	    if (eventFilterPrice != null && !eventFilterPrice.isEmpty()) {
	        String[] priceRange = eventFilterPrice.split("-");
	        minPrice = Double.parseDouble(priceRange[0]);
	        maxPrice = priceRange.length > 1 ? Double.parseDouble(priceRange[1]) : Double.MAX_VALUE;
	    }

	    List<Event> events;

	    /* Filter: topic + price range */
	    if (eventFilterTopic != null && eventFilterPrice != null && !eventFilterPrice.isEmpty())
	        events = eventRepo.findByTopicAndPriceBetween(eventFilterTopic, minPrice, maxPrice).get();
	    /* Filter: topic */
	    else if (eventFilterTopic != null)
	        events = eventRepo.findByTopic(eventFilterTopic).get();
	    /* Filter: price range */
	    else if (eventFilterPrice != null && !eventFilterPrice.isEmpty())
	        events = eventRepo.findByPriceBetween(minPrice, maxPrice).get();
	    /* No filters */
	    else events = (List<Event>) eventRepo.findAll();

	    /* Sort list */
	    return events.stream()
	            .sorted(Comparator.comparing(Event::getDate).thenComparing(Event::getTime))
	            .collect(Collectors.toList());
	}
	
	@Override
	public ResponseEntity<byte[]> getEventimage(Long id) {
		
		Optional<Event> event = eventRepo.findById(id);
		
		if (event.isPresent() && event.get().getImage() != null) {
			
	        String imageName = event.get().getImageName();
	        String extension = imageName.substring(imageName.lastIndexOf(".") + 1).toLowerCase();
	        MediaType mediaType;
	        
	        if ("jpg".equals(extension) || "jpeg".equals(extension)) mediaType = MediaType.IMAGE_JPEG;
	        else if ("png".equals(extension)) mediaType = MediaType.IMAGE_PNG;
	        else return ResponseEntity.notFound().build();
	        
			return ResponseEntity.ok()
					.header(HttpHeaders.CONTENT_DISPOSITION, "inline;filename=\"" + event.get().getImageName() + "\"")
					.contentType(mediaType)
	                .body(event.get().getImage());
		}

		return ResponseEntity.notFound().build();
	}

	@Override
	public List<Event> findByDate(LocalDate date) {
		return eventRepo.findByDate(date).get();
	}
}
