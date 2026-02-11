package com.springBoot_ITConference;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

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

import domain.Location;
import domain.Speaker;
import repository.EventRepository;
import repository.LocationRepository;
import repository.SpeakerRepository;
import repository.UserRepository;
import service.LocationService;
import service.SpeakerService;

@SpringBootTest
@AutoConfigureMockMvc
class ManagementControllerTest {

	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private SpeakerService mockSpeakerService;
	@MockitoBean
	private LocationService mockLocationService;
	
	@MockitoBean
	private UserRepository mockUserRepo;
	@MockitoBean
	private EventRepository mockEventRepo;
	@MockitoBean
	private SpeakerRepository mockSpeakerRepo;
	@MockitoBean
	private LocationRepository mockLocationRepo;
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetManagementListRequest() throws Exception {
		
		mockMvc.perform(get("/management"))
		.andExpect(view().name("management"))
		.andExpect(status().isOk())
		.andExpect(model().attributeExists("page"))
		.andExpect(model().attributeExists("speakerList"))
		.andExpect(model().attributeExists("locationList"));
	}
	
	
	// LOCATION MANAGEMENT
	// ==================
	
	private Location createLocation(String locationcode, int capacity) {
		Location loc = new Location(locationcode, capacity);
		return loc;
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetLocationAddForm() throws Exception {
	    
		mockMvc.perform(get("/management/location/editOrAdd"))
		.andExpect(status().isOk())
		.andExpect(view().name("editOrAddLocation"))
		.andExpect(model().attributeExists("location"))
		.andExpect(model().attribute("locationId", (Object) null));
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetLocationEditForm() throws Exception {
		
		// Arrange - Aanmaken fake lokaal
		Location existingLocation = createLocation("A001", 20);
		
		// Act - Verwachte uitkomst definiëren
		when(mockLocationRepo.findById(1L)).thenReturn(Optional.of(existingLocation));
		
		// Assert - Testen op correct resultaat
		mockMvc.perform(get("/management/location/editOrAdd").param("id", "1"))
		.andExpect(status().isOk())
		.andExpect(view().name("editOrAddLocation"))
		.andExpect(model().attributeExists("location"))
		.andExpect(model().attribute("locationId", 1L));
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetLocationEditFormNotFound() throws Exception {
		
		// Act - Verwachte uitkomst definiëren
	    when(mockLocationRepo.findById(999L)).thenReturn(Optional.empty());

	    // Assert - Testen op correct resultaat
	    mockMvc.perform(get("/management/location/editOrAdd").param("id", "999"))
	    .andExpect(status().is3xxRedirection())
	    .andExpect(redirectedUrl("/error/404"));
	}
	
	@Test
	@WithMockUser(username = "user@example.com", roles = { "USER" })
	public void testGetLocationEditFormNotAdminForbidden() throws Exception {
		
		// Assert - Testen op correct resultaat
	    mockMvc.perform(get("/management/location/editOrAdd"))
	    .andExpect(status().isForbidden());
	}
	
	private static Stream<Arguments> validLocationData() {
		return Stream.of(
			// correcte locationcode: Naam van het lokaal moet beginnen met een letter, gevolgd door 3 cijfers
			Arguments.of("A001", 20),
			Arguments.of("C513", 20),
			Arguments.of("X999", 20),
			// correcte capaciteit: Capaciteit is groter dan 0 en kleiner of gelijk aan 50
			Arguments.of("A001", 1),
			Arguments.of("A001", 20),
			Arguments.of("A001", 50)
		);
	}
	
	private static Stream<Arguments> invalidLocationData() {
		return Stream.of(
			// correcte locationcode: Naam van het lokaal moet beginnen met een letter, gevolgd door 3 cijfers
			Arguments.of("000A", 20, new String[]{"locationcode"}),
			Arguments.of("0001", 20, new String[]{"locationcode"}),
			Arguments.of("A01B", 20, new String[]{"locationcode"}),
			Arguments.of("ABCD", 20, new String[]{"locationcode"}),
			Arguments.of("1A23", 20, new String[]{"locationcode"}),
			Arguments.of("a1234", 20, new String[]{"locationcode"}),
			Arguments.of("Z12", 20, new String[]{"locationcode"}),
			Arguments.of("AA12", 20, new String[]{"locationcode"}),
			Arguments.of(" A123", 20, new String[]{"locationcode"}),
			Arguments.of("A12 ", 20, new String[]{"locationcode"}),
			Arguments.of("A12B", 20, new String[]{"locationcode"}),
			Arguments.of("", 20, new String[]{"locationcode"}),
			Arguments.of("A12#", 20, new String[]{"locationcode"}),
			// correcte capaciteit: Capaciteit is groter dan 0 en kleiner of gelijk aan 50
			Arguments.of("A001", -10, new String[]{"capacity"}),
			Arguments.of("A001", 0, new String[]{"capacity"}),
			Arguments.of("A001", 51, new String[]{"capacity"}),
			Arguments.of("A001", 100, new String[]{"capacity"})
		);
	}
	
	@ParameterizedTest
	@MethodSource("validLocationData")
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testPostRequestValidLocation(String locationcode, int capacity) throws Exception {
	    
		// Arrange - Aanmaken fake location
		Location validLocation = createLocation(locationcode, capacity);
	    
	    // Assert - Testen op correct resultaat
	    mockMvc.perform(post("/management/location/editOrAdd")
	    .flashAttr("location", validLocation)
	    .with(csrf()))
	    .andExpect(status().is3xxRedirection())
	    .andExpect(redirectedUrl("/management"))
	    .andExpect(flash().attribute("newLocationCode", locationcode))
	    .andExpect(flash().attribute("newCapacity", capacity))
	    .andExpect(flash().attribute("change", "management.location.added"));
	}
	
	@ParameterizedTest
	@MethodSource("invalidLocationData")
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testPostRequestinValidLocation(String locationcode, int capacity, String[] expectedErrors) throws Exception {
	    
		// Arrange - Aanmaken fake location
		Location invalidLocation = createLocation(locationcode, capacity);
	    
	    // Assert - Testen op correct resultaat
	    mockMvc.perform(post("/management/location/editOrAdd")
	    .flashAttr("location", invalidLocation)
	    .with(csrf()))
	    .andExpect(status().isOk())
		.andExpect(view().name("editOrAddLocation"))
		.andExpect(model().attributeHasFieldErrors("location", expectedErrors));
	}
	
	
	
	// SPEAKER MANAGEMENT
	// ==================
	
	private Speaker createSpeaker(String firstname, String lastname) {
		Speaker speaker = new Speaker(firstname, lastname);
		return speaker;
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetSpeakerAddForm() throws Exception {
	    
		mockMvc.perform(get("/management/speaker/editOrAdd"))
		.andExpect(status().isOk())
		.andExpect(view().name("editOrAddSpeaker"))
		.andExpect(model().attributeExists("speaker"))
		.andExpect(model().attribute("speakerId", (Object) null));
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetSpeakerEditForm() throws Exception {
		
		// Arrange - Aanmaken fake lokaal
		Speaker existingSpeaker = createSpeaker("John", "Doe");
		
		// Act - Verwachte uitkomst definiëren
		when(mockSpeakerRepo.findById(1L)).thenReturn(Optional.of(existingSpeaker));
		
		// Assert - Testen op correct resultaat
		mockMvc.perform(get("/management/speaker/editOrAdd").param("id", "1"))
		.andExpect(status().isOk())
		.andExpect(view().name("editOrAddSpeaker"))
		.andExpect(model().attributeExists("speaker"))
		.andExpect(model().attribute("speakerId", 1L));
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetSpeakerEditFormNotFound() throws Exception {
		
		// Act - Verwachte uitkomst definiëren
	    when(mockSpeakerRepo.findById(999L)).thenReturn(Optional.empty());

	    // Assert - Testen op correct resultaat
	    mockMvc.perform(get("/management/speaker/editOrAdd").param("id", "999"))
	    .andExpect(status().is3xxRedirection())
	    .andExpect(redirectedUrl("/error/404"));
	}
	
	@Test
	@WithMockUser(username = "user@example.com", roles = { "USER" })
	public void testGetSpeakerEditFormNotAdminForbidden() throws Exception {
		
		// Assert - Testen op correct resultaat
	    mockMvc.perform(get("/management/speaker/editOrAdd"))
	    .andExpect(status().isForbidden());
	}
	
	private static Stream<Arguments> validSpeakerData() {
	    return Stream.of(
	        Arguments.of("Jan", "Peeters"),
	        Arguments.of("Zoë", "De Smet"),
	        Arguments.of("Jean-Luc", "Van 't Hof"),
	        Arguments.of("Renée", "D'Hondt"),
	        Arguments.of("Olivier", "Lefèvre"),
	        Arguments.of("Anne Marie", "Van der Meer")
	    );
	}
	
	private static Stream<Arguments> invalidSpeakerData() {
	    return Stream.of(
	        // Enkel foutieve voornamen
	        Arguments.of("", "Peeters", new String[]{"firstname"}),
	        Arguments.of(" ", "Peeters", new String[]{"firstname"}),
	        Arguments.of(" /t", "Peeters", new String[]{"firstname"}),
	        Arguments.of("J4n", "Peeters", new String[]{"firstname"}),
	        Arguments.of("Jan!", "Peeters", new String[]{"firstname"}),
	        Arguments.of("123", "Peeters", new String[]{"firstname"}),
	        Arguments.of("!!!", "Peeters", new String[]{"firstname"}),

	        // Enkel foutieve achternamen
	        Arguments.of("Jan", "", new String[]{"lastname"}),
	        Arguments.of("Jan", " ", new String[]{"lastname"}),
	        Arguments.of("Jan", " /t", new String[]{"lastname"}),
	        Arguments.of("Jan", "Peet3rs", new String[]{"lastname"}),
	        Arguments.of("Jan", "P#eters", new String[]{"lastname"}),
	        Arguments.of("Jan", "456", new String[]{"lastname"}),
	        Arguments.of("Jan", "@VanHalen", new String[]{"lastname"}),

	        // Beide foutief
	        Arguments.of("", "", new String[]{"firstname", "lastname"}),
	        Arguments.of("123", "456", new String[]{"firstname", "lastname"}),
	        Arguments.of("!!!", "###", new String[]{"firstname", "lastname"})
	    );
	}
	
	@ParameterizedTest
	@MethodSource("validSpeakerData")
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testPostRequestValidSpeaker(String firstname, String lastname) throws Exception {
	    
		// Arrange - Aanmaken fake speaker
		Speaker validSpeaker = createSpeaker(firstname, lastname);
	    
	    // Assert - Testen op correct resultaat
	    mockMvc.perform(post("/management/speaker/editOrAdd")
	    .flashAttr("speaker", validSpeaker)
	    .with(csrf()))
	    .andExpect(status().is3xxRedirection())
	    .andExpect(redirectedUrl("/management"))
	    .andExpect(flash().attribute("newFirstname", firstname))
	    .andExpect(flash().attribute("newLastname", lastname))
	    .andExpect(flash().attribute("change", "management.location.added"));
	}
	
	@ParameterizedTest
	@MethodSource("invalidSpeakerData")
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testPostRequestinValidSpeaker(String firstname, String lastname, String[] expectedErrors) throws Exception {
	    
		// Arrange - Aanmaken fake speaker
		Speaker invalidSpeaker = createSpeaker(firstname, lastname);
	    
	    // Assert - Testen op correct resultaat
	    mockMvc.perform(post("/management/speaker/editOrAdd")
	    .flashAttr("speaker", invalidSpeaker)
	    .with(csrf()))
	    .andExpect(status().isOk())
		.andExpect(view().name("editOrAddSpeaker"))
		.andExpect(model().attributeHasFieldErrors("speaker", expectedErrors));
	}
}
