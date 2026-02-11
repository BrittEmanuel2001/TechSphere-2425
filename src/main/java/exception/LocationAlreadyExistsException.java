package exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class LocationAlreadyExistsException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	@Getter private String locationcode;
}
