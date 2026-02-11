package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import domain.Event;
import domain.Topic;
import domain.MyUser;
import repository.EventRepository;
import repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {
	
	@Autowired
	private EventRepository eventRepo;
	
	@Autowired
	private UserRepository userRepo;

    @Override
    public void toggleFavoriteEvent(MyUser user, Long eventId) {
    	
    	Event event = eventRepo.findById(eventId).get();
    	
        if (user.getFavoriteEvents().contains(event))
            user.removeFavoriteEvent(event);
        else
            user.addFavoriteEvent(event);
        
        userRepo.save(user);
    }

	@Override
	public List<Event> getFilteredFavoriteEvents(MyUser user, Topic eventFilterTopic, String eventFilterPrice) {
		
		Set<Event> events = user.getFavoriteEvents();
		List<Event> eventList = new ArrayList<>(events);

		/* Filter: topic */
        if (eventFilterTopic != null)
        	eventList = eventList.stream()
                .filter(event -> event.getTopic() == eventFilterTopic)
                .collect(Collectors.toList());
        
        /* Filter: price range */
        if (eventFilterPrice != null && !eventFilterPrice.isEmpty()) {
            String[] priceRange = eventFilterPrice.split("-");
            double minPrice = Double.parseDouble(priceRange[0]);
            double maxPrice = priceRange.length > 1 ? Double.parseDouble(priceRange[1]) : Double.MAX_VALUE;

            eventList = eventList.stream()
                    .filter(event -> event.getPrice() >= minPrice && event.getPrice() < maxPrice)
                    .collect(Collectors.toList());
        }
        
        /* Sorting */
        eventList = eventList.stream()
                .sorted(Comparator.comparing((Event event) -> event.getDate())
                        .thenComparing(event -> event.getTime())
                        .thenComparing(event -> event.getName()))
                .collect(Collectors.toList());

        return eventList;
	}
	
	@Override
	public List<Event> getRandomRecommendedEvents(MyUser user, int count) {
		
	    List<Event> recommendedEvents = new ArrayList<>();
	    
	    while (recommendedEvents.size() < count) {
	        Pageable pageable = PageRequest.of(0, count);
	        List<Event> randomEvents = eventRepo.findRandomEvents(pageable).get();
	        
	        if (user == null)
	        	return randomEvents;

	        randomEvents = randomEvents.stream()
	            .filter(event -> !user.getFavoriteEvents().contains(event))
	            .collect(Collectors.toList());
	        recommendedEvents.addAll(randomEvents);

	        if (recommendedEvents.size() >= count)
	            recommendedEvents = recommendedEvents.subList(0, count);
	    }

	    return recommendedEvents;
	}
}
