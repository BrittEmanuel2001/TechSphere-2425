package exception;

import lombok.Getter;

public class SpeakerAlreadyExistsException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	@Getter private String firstname;
	@Getter private String lastname;
}
