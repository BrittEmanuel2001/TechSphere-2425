package service;

import java.util.List;

import domain.Event;
import domain.Topic;
import domain.MyUser;

public interface UserService {

	List<Event> getFilteredFavoriteEvents(MyUser user, Topic eventFilterTopic, String eventFilterPrice);
	void toggleFavoriteEvent(MyUser user, Long eventId);
	List<Event> getRandomRecommendedEvents(MyUser user, int count);
}
