package domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Builder
@EqualsAndHashCode(of = "username")
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Table(name = "users")
public class MyUser implements Serializable {

	private static final long serialVersionUID = 1L;
	public static final int MAX_FAVORITES = 5;
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Getter(AccessLevel.NONE)
    private long id;
	
	private String username;
	private String password;
	
	@Enumerated(EnumType.STRING)
	private Role role;
	
	@ManyToMany
	@Builder.Default
    private Set<Event> favoriteEvents = new HashSet<>();
	
	public MyUser(String username, String password, Role role) {
		this.username = username;
		setPassword(password);
		this.role = role;
	}

	public Set<Event> getFavoriteEvents(){
    	return Collections.unmodifiableSet(favoriteEvents);
    }
	
	public void addFavoriteEvent(Event event) {
		if(favoriteEvents.size() < MAX_FAVORITES)
			favoriteEvents.add(event);
		return;
    }

    public void removeFavoriteEvent(Event event) {
    	favoriteEvents.remove(event);
    }
}
