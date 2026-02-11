package com.springBoot_ITConference;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import domain.Event;
import domain.Location;
import domain.Speaker;
import domain.Topic;
import repository.EventRepository;
import repository.LocationRepository;
import repository.SpeakerRepository;
import repository.UserRepository;
import service.EventService;
import service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
class EventControllerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private UserService mockUserService;
	@MockitoBean
	private EventService mockEventService;
	
	@MockitoBean
	private EventRepository mockEventRepo;
	@MockitoBean
	private LocationRepository mockLocationRepo;
	@MockitoBean
	private SpeakerRepository mockSpeakerRepo;
	@MockitoBean
	private UserRepository mockUserRepo;
	
	private static Location l1 = new Location(1L, "A001", 20);
	private static Location l2 = new Location(2L, "B001", 30);
	private static Speaker s1 = new Speaker(1L, "Britt", "Emanuel", null);
	private static Speaker s2 = new Speaker(2L, "Alex", "Emanuel", null);
	private static Speaker s3 = new Speaker(3L, "John", "Doe", null);
	private static Speaker s4 = new Speaker(4L, "Jane", "Smith", null);;
	
	private Event createEvent() {
	    return createEvent("Webinar: Digitale Transformatie", l1,
	        LocalDate.of(2025, 6, 20), LocalTime.of(10, 0), "1111",
	        44, 30.00, Topic.AI, List.of(s1, s2, s3)
	    );
	}
	
	private Event createEvent(String name, Location location, LocalDate date, LocalTime time, String beamercode,
            int beamercheck, Double price, Topic topic, List<Speaker> speakers) {
		Event event = new Event(name, location, date, time, beamercode, beamercheck, price, topic);
		speakers.forEach(event::addSpeaker);
		return event;
	}

	@Test
	public void testGetDetailEvent() throws Exception {
		
		// Arrange - Aanmaken fake event
		Event expectedEvent = createEvent();
		
		// Act - Verwachte uitkomst definiëren
		when(mockEventRepo.findById(1L)).thenReturn(Optional.of(expectedEvent));
		when(mockUserService.getRandomRecommendedEvents(null, 3)).thenReturn(List.of());
		
		// Assert - Testen op correct resultaat
		mockMvc.perform(get("/event/1"))
		.andExpect(status().isOk())
		.andExpect(view().name("event"))
		.andExpect(model().attributeExists("event"))
		.andExpect(model().attribute("event", expectedEvent))
		.andExpect(model().attributeExists("topics"))
        .andExpect(model().attributeExists("maxEvents"))
        .andExpect(model().attributeExists("randomEvents"));
	}
	
	@Test
	public void testGetNoEventFound() throws Exception {
		
		// Act - Verwachte uitkomst definiëren
		when(mockEventRepo.findById(1L)).thenReturn(Optional.empty());
		
		// Assert - Testen op correct resultaat
		mockMvc.perform(get("/event/1"))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("/error/404"));
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetEventAddForm() throws Exception {
		
		// Act - Verwachte uitkomst definiëren
		when(mockSpeakerRepo.findAll()).thenReturn(List.of());
	    when(mockLocationRepo.findAll()).thenReturn(List.of());
	    
	    // Assert - Testen op correct resultaat
		mockMvc.perform(get("/event/editOrAdd"))
		.andExpect(status().isOk())
		.andExpect(view().name("editOrAddEvent"))
		.andExpect(model().attributeExists("event"))
        .andExpect(model().attributeExists("topics"))
        .andExpect(model().attributeExists("allSpeakers"))
        .andExpect(model().attributeExists("allLocations"))
        .andExpect(model().attribute("eventId", (Object) null));
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetEventEditForm() throws Exception {
		
		// Arrange - Aanmaken fake event
		Event existingEvent = createEvent();
	    
	    // Act - Verwachte uitkomst definiëren
	    when(mockEventRepo.findById(1L)).thenReturn(Optional.of(existingEvent));
	    when(mockSpeakerRepo.findAll()).thenReturn(List.of(s1, s2, s3, s4));
	    when(mockLocationRepo.findAll()).thenReturn(List.of(l1, l2));
	    
	    // Assert - Testen op correct resultaat
	    mockMvc.perform(get("/event/editOrAdd").param("id", "1"))
	    .andExpect(status().isOk())
	    .andExpect(view().name("editOrAddEvent"))
	    .andExpect(model().attributeExists("event"))
	    .andExpect(model().attribute("event", existingEvent))
	    .andExpect(model().attributeExists("topics"))
	    .andExpect(model().attributeExists("allSpeakers"))
	    .andExpect(model().attributeExists("allLocations"))
	    .andExpect(model().attribute("eventId", 1L));
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetEventEditFormNotFound() throws Exception {
		
		// Act - Verwachte uitkomst definiëren
	    when(mockEventRepo.findById(999L)).thenReturn(Optional.empty());

	    // Assert - Testen op correct resultaat
	    mockMvc.perform(get("/event/editOrAdd").param("id", "999"))
	    .andExpect(status().is3xxRedirection())
	    .andExpect(redirectedUrl("/error/404"));
	}
	
	@Test
	@WithMockUser(username = "user@example.com", roles = { "USER" })
	public void testGetEventEditFormNotAdminForbidden() throws Exception {
		
		// Assert - Testen op correct resultaat
	    mockMvc.perform(get("/event/editOrAdd"))
	    .andExpect(status().isForbidden());
	}
	
	private static Stream<Arguments> validEventData() {
		return Stream.of(
			// correcte naam: naam moet beginnen met een letter
			Arguments.of("A", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2)),
			Arguments.of("b", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2)),
			Arguments.of("Valid Event 1", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2)),
			// correcte sprekers: meerdere mogelijk, maximum 3
			Arguments.of("Valid Event 2", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1)),
			Arguments.of("Valid Event 3", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2)),
			Arguments.of("Valid Event 4", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2, s3)),
			// correcte datum: de datum moet binnen de conferentieperiode vallen (kies zelf een conferentieperiode)
			Arguments.of("Valid Event 5", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1)),
			Arguments.of("Valid Event 6", l1, LocalDate.of(2025,6,20), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1)),
			Arguments.of("Valid Event 7", l1, LocalDate.of(2025,6,21), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1)),
			// correcte beamercheck: tweecijferige checksum - rest bij deling door 97 van de beamercode
			Arguments.of("Valid Event 8", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "2222", 88, 30.0, Topic.AI, List.of(s1)),
			Arguments.of("Valid Event 9", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "8888", 61, 30.0, Topic.AI, List.of(s1)),
			Arguments.of("Valid Event 10", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), null, 0, 30.0, Topic.AI, List.of(s1)),
			// correcte prijs: moet groter of gelijk zijn aan 9,99 en kleiner dan 100
			Arguments.of("Valid Event 11", l1, LocalDate.of(2025,6,18), LocalTime.of(14,0), "1234", 70, 9.99, Topic.BIG_DATA, List.of(s1)),
			Arguments.of("Valid Event 12", l1, LocalDate.of(2025,6,18), LocalTime.of(14,0), "1234", 70, 40.00, Topic.BIG_DATA, List.of(s1)),
			Arguments.of("Valid Event 13", l1, LocalDate.of(2025,6,18), LocalTime.of(14,0), "1234", 70, 99.99, Topic.BIG_DATA, List.of(s1)),
			
			// random
			Arguments.of("Webinar: Digitale Transformatie", l1, LocalDate.of(2025, 6, 20), LocalTime.of(10, 0), "1111", 44, 30.00, Topic.AI, List.of(s1, s2)),
		    Arguments.of("Masterclass Data Science", l2, LocalDate.of(2025, 6, 19), LocalTime.of(13, 30), "1234", 70, 55.00, Topic.BIG_DATA, List.of(s3)),
		    Arguments.of("Introductie Machine Learning", l1, LocalDate.of(2025, 6, 21), LocalTime.of(9, 30), "2222", 88, 40.00, Topic.AI, List.of(s1, s4, s3)),
		    Arguments.of("Business Strategy Seminar", l2, LocalDate.of(2025, 6, 20), LocalTime.of(16, 0), "8888", 61, 60.00, Topic.DEVOPS, List.of(s2)),
		    Arguments.of("Cybersecurity Deep Dive", l1, LocalDate.of(2025, 6, 18), LocalTime.of(14, 0), "4598", 39, 30.00, Topic.CYBER_SECURITY, List.of(s4, s1))
		);
	}
	
	private static Stream<Arguments> invalidEventData() {
		return Stream.of(
			// correcte naam: naam moet beginnen met een letter
			Arguments.of("1Invalid", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"name"}),
			Arguments.of("_underscore", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"name"}),
			Arguments.of("!Test", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"name"}),
			Arguments.of("	Test", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"name"}),
			Arguments.of(" Test", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"name"}),
			Arguments.of("", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"name"}),
			
			// correcte sprekers: meerdere mogelijk, maximum 3 (+ niet 2x dezelfde)
			// 4 sprekers kunnen niet getest worden, want wordt tegengehouden in event als "if (speakers.size() < 3) speakers.add(speaker);"
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(), new String[]{"speakers"}),
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s1), new String[]{"speakers"}),
			
			// correcte lokaal: verplicht
			Arguments.of("inValid Event", null, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"location"}),
			
			// correcte datum: de datum moet binnen de conferentieperiode vallen (kies zelf een conferentieperiode)
			Arguments.of("inValid Event", l1, LocalDate.of(2024,6,18), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"date"}),
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,17), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"date"}),
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,22), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"date"}),
			Arguments.of("inValid Event", l1, LocalDate.of(2026,6,21), LocalTime.of(10,0), "1234", 70, 30.0, Topic.AI, List.of(s1, s2), new String[]{"date"}),
			
			// correcte beamercode: viercijferige code om de beamer te activeren
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "123", 26, 30.0, Topic.AI, List.of(s1, s2), new String[]{"beamercode"}),
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "12345", 26, 30.0, Topic.AI, List.of(s1, s2), new String[]{"beamercode"}),
			
			// correcte beamercheck: tweecijferige checksum - rest bij deling door 97 van de beamercode
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 69, 30.0, Topic.AI, List.of(s1, s2), new String[]{"beamercheck"}),
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 71, 30.0, Topic.AI, List.of(s1, s2), new String[]{"beamercheck"}),
			
			// correcte prijs: moet groter of gelijk zijn aan 9,99 en kleiner dan 100
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 5.0, Topic.AI, List.of(s1, s2), new String[]{"price"}),
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 9.98, Topic.AI, List.of(s1, s2), new String[]{"price"}),
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 100.0, Topic.AI, List.of(s1, s2), new String[]{"price"}),
			Arguments.of("inValid Event", l1, LocalDate.of(2025,6,18), LocalTime.of(10,0), "1234", 70, 300.0, Topic.AI, List.of(s1, s2), new String[]{"price"})
		);
	}
	
	@ParameterizedTest
	@MethodSource("validEventData")
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testPostRequestValidEvent(String name, Location location, LocalDate date, LocalTime time, String beamercode,
            int beamercheck, Double price, Topic topic, List<Speaker> speakers) throws Exception {
	    
		// Arrange - Aanmaken fake event
		Event validEvent = createEvent(name, location, date, time, beamercode, beamercheck, price, topic, speakers);
	    
		// Act - Verwachte uitkomst definiëren
		when(mockEventRepo.findTopByOrderByIdDesc()).thenReturn(validEvent);
	    
	    // Assert - Testen op correct resultaat
	    mockMvc.perform(post("/event/editOrAdd")
	    .flashAttr("event", validEvent)
	    .with(csrf()))
	    .andExpect(status().is3xxRedirection())
	    .andExpect(redirectedUrl("/event/" + validEvent.getId()));
	}
	
	@ParameterizedTest
	@MethodSource("invalidEventData")
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testPostRequestinValidEvent(String name, Location location, LocalDate date, LocalTime time, String beamercode,
            int beamercheck, Double price, Topic topic, List<Speaker> speakers, String[] expectedErrors) throws Exception {
		
		// Arrange - Aanmaken fake event
		Event invalidEvent = createEvent(name, location, date, time, beamercode, beamercheck, price, topic, speakers);
		
		// Assert - Testen op correct resultaat
		mockMvc.perform(post("/event/editOrAdd")
		.flashAttr("event", invalidEvent)
		.with(csrf()))
		.andExpect(status().isOk())
		.andExpect(view().name("editOrAddEvent"))
		.andExpect(model().attributeHasFieldErrors("event", expectedErrors));
	}
}
