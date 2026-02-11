package domain;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@Getter
@Setter
public class Speaker implements Serializable {

	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Setter(AccessLevel.NONE)
    private long id;

	@NotBlank(message = "{validation.firstname.NotBlank.message}")
	@Pattern(regexp = "^[A-Za-zÀ-ÿ\\s'-]+$", message = "{validation.firstname.Pattern.message}")
	private String firstname;
	@NotBlank(message = "{validation.lastname.NotBlank.message}")
	@Pattern(regexp = "^[A-Za-zÀ-ÿ\\s'-]+$", message = "{validation.lastname.Pattern.message}")
	private String lastname;
	
	@ManyToMany(mappedBy = "speakers")
	@JsonIgnore
    private Set<Event> events = new HashSet<>();
	
	public Speaker(String firstname, String lastname) {
		this.firstname = firstname;
		this.lastname = lastname;
	}
	
	@Override
    public String toString() {
        return firstname + " " + lastname;
    }
}
