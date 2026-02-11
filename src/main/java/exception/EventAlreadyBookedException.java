package exception;

import java.time.LocalDate;
import java.time.LocalTime;

import domain.Location;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class EventAlreadyBookedException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	@Getter private String name;
	@Getter private LocalDate date;
	@Getter private LocalTime time;
	@Getter private Location location;
}
