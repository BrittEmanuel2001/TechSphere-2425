package exception;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class EventnameAlreadyExistsOnDayException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	@Getter private String name;
	@Getter private LocalDate date;
}
