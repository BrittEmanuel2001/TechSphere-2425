package domain;

import java.io.Serializable;

import org.hibernate.validator.constraints.Range;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"id", "locationcode", "capacity"})
public class Location implements Serializable {
	
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Setter(AccessLevel.NONE)
	private long id;
	
	@Pattern(regexp = "^[A-Za-z]\\d{3}$", message = "{validation.locationcode.Pattern.message}")
	private String locationcode;
	
	@Range(min = 1, max = 50, message = "{validation.capacity.Range.message}")
	private int capacity;
	
	public Location(String locationcode, int capacity) {
		this.locationcode = locationcode;
		this.capacity = capacity;
	}
}
