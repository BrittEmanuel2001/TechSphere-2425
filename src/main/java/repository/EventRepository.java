package repository;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import domain.Event;
import domain.Location;
import domain.Topic;

public interface EventRepository extends CrudRepository<Event, Long> {
	
	@Query("SELECT e FROM Event e ORDER BY function('RAND')")
	Optional<List<Event>> findRandomEvents(Pageable pageable);
	
	Event findTopByOrderByIdDesc();
	
	Optional<Event> findByDateAndTimeAndLocation(LocalDate date, LocalTime time, Location location);
	Optional<Event> findByNameAndDate(String name, LocalDate date);
	
	Optional<List<Event>> findByPriceBetween(double minPrice, double maxPrice);
	Optional<List<Event>> findByTopic(Topic topic);
	Optional<List<Event>> findByTopicAndPriceBetween(Topic topic, double minPrice, double maxPrice);
	
	Optional<List<Event>> findByDate(LocalDate date);
}
