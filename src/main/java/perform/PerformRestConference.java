package perform;

import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.web.reactive.function.client.WebClient;

import domain.Event;
import reactor.core.publisher.Mono;

public class PerformRestConference {
	
	private final String SERVER_URI = "http://localhost:8080/rest";
	private WebClient webClient = WebClient.create();

	public PerformRestConference() {
		System.out.println("\n------- GET ALL EVENTS BY A CERTAIN DATE (18-06-2025) -------");
		getAllEventsByDate("18-06-2025");
		System.out.println("\n------- GET ALL EVENTS BY A CERTAIN DATE (20-06-2025) -------");
		getAllEventsByDate("20-06-2025");
		
		System.out.println("\n------- GET THE CAPACITY OF A CERTAIN LOCATION -------");
		System.out.println();
		IntStream.rangeClosed(1, 3).forEach(number -> {
			try {
				System.out.printf("--- GET CAPACITY OF LOCATION %d --- %n", number);
				getCapacityOfLocation(number);
			} catch(Exception e) {
				System.out.println(e.getMessage());
			}
		});
	}
	
	private void getAllEventsByDate(String date) {
		webClient.get()
		.uri(SERVER_URI + "/events/" + date)
		.retrieve()
		.bodyToFlux(Event.class)
		.flatMap(event -> {
			printEventData(event);
			return Mono.empty();
		})
		.blockLast();
	}

	private void printEventData(Event event) {
	    System.out.println("\n=== Event ID: " + event.getId() + " - " + event.getName() + " ===");
	    System.out.println();
	    
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
	    System.out.printf("Date       : %s%n", event.getDate().format(formatter));
	    System.out.printf("Time       : %s%n", event.getTime());
	    System.out.printf("Topic      : %s%n", event.getTopic());
	    System.out.printf("Price      : €%.2f%n", event.getPrice());
	    
	    String speakers = event.getSpeakers().isEmpty() ? "None" :
	        event.getSpeakers().stream()
	            .map(Object::toString)
	            .collect(Collectors.joining(", "));
	    System.out.printf("Speakers   : %s%n", speakers);
	    
	    System.out.printf("Location   : %s%n", event.getLocation() != null ? event.getLocation().getLocationcode() : "N/A");
	    System.out.printf("Beamercode : %s%n", event.getBeamercode() != null ? event.getBeamercode() : "N/A");
	    System.out.printf("Beamercheck: %d%n", event.getBeamercheck());
	    System.out.printf("Image      : %s%n", event.getImageName() != null ? event.getImageName() : "N/A");
	    
	    System.out.println("\nDescription:");
	    System.out.println(event.getDescription() != null ? event.getDescription() : "No description available.");
	    
	    System.out.println();
	    System.out.println("---------");
	}

	private void getCapacityOfLocation(int number) {
	    Integer capacity = webClient.get()
	            .uri(SERVER_URI + "/locations/" + number + "/capacity")
	            .retrieve()
	            .bodyToMono(Integer.class)
	            .block();

	    System.out.printf(">>> Capacity of Location %d: %d%n%n", number, capacity != null ? capacity : 0);
	}
}
