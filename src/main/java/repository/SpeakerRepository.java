package repository;

import org.springframework.data.repository.CrudRepository;

import domain.Speaker;

public interface SpeakerRepository extends CrudRepository<Speaker, Long> {
	boolean existsByFirstnameAndLastname(String firstname, String lastname);
}
