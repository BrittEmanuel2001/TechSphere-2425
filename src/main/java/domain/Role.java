package domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Role {
	USER("role.USER"), ADMIN("role.ADMIN");
	
	private final String roleDisplay;
}
