package com.springBoot_ITConference;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import domain.Event;
import domain.Location;
import domain.Speaker;
import domain.Topic;
import service.ConferenceService;

@SpringBootTest
class ConferenceRestControllerTest {
	
	@Mock
	private ConferenceService mock;
	private ConferenceRestController controller;
	private MockMvc mockMvc;
	
	private final String NAME = "test";
	private final List<Speaker> SPEAKERS = List.of(new Speaker(1L, "Britt", "Emanuel", null));
	
	private LocalDate expectedFormattedDate;
	private final LocalDate DATE = LocalDate.of(2025, 6, 18);
	private final LocalTime TIME = LocalTime.of(10, 0);
	
	private final Topic TOPIC = Topic.AI;
	private final Double PRICE = 30.0;
	private final Location LOCATION = new Location("A001", 30);
	private final String BEAMERCODE = "1234";
	private final int BEAMERCHECK = 70;
	
	@BeforeEach
	public void before() {
		MockitoAnnotations.openMocks(this);
		controller = new ConferenceRestController();
		mockMvc = standaloneSetup(controller).build();
		ReflectionTestUtils.setField(controller, "conferenceService", mock);
	}

	private Event anEvent(String name, Location location, int year, int month, int day, LocalTime time, 
			String beamercode, int beamercheck, Double price, Topic topic, List<Speaker> speakers) {
		
		expectedFormattedDate = LocalDate.of(year, month, day);
		Event event = new Event(name, location, expectedFormattedDate, time, beamercode, beamercheck, price, topic);
		speakers.forEach(event::addSpeaker);
		return event;
	}
	
	private void performRest(String uri) throws Exception {
		mockMvc.perform(get(uri))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$[0].id").value(0))
		.andExpect(jsonPath("$[0].name").value(NAME))
		.andExpect(jsonPath("$[0].speakers[0].firstname").value(SPEAKERS.getFirst().getFirstname()))
		.andExpect(jsonPath("$[0].speakers[0].lastname").value(SPEAKERS.getFirst().getLastname()))
		.andExpect(jsonPath("$[0].date[0]").value(expectedFormattedDate.getYear()))
		.andExpect(jsonPath("$[0].date[1]").value(expectedFormattedDate.getMonthValue()))
		.andExpect(jsonPath("$[0].date[2]").value(expectedFormattedDate.getDayOfMonth()))
		.andExpect(jsonPath("$[0].time[0]").value(TIME.getHour()))
		.andExpect(jsonPath("$[0].time[1]").value(TIME.getMinute()))
		.andExpect(jsonPath("$[0].topic").value(TOPIC.toString()))
		.andExpect(jsonPath("$[0].price").value(PRICE))
		.andExpect(jsonPath("$[0].locationcode.locationcode").value(LOCATION.getLocationcode()))
		.andExpect(jsonPath("$[0].beamercode").value(BEAMERCODE))
		.andExpect(jsonPath("$[0].beamercheck").value(BEAMERCHECK));
	}
	
	@ParameterizedTest
	@CsvSource(value = {
	    "18-06-2025\t2025\t6\t18",
	    "19-06-2025\t2025\t6\t19",
	    "21-06-2025\t2025\t6\t21"
	}, delimiter = '\t')
	public void testGetEventsByDate_isOk(String dateString, int year, int month, int day) throws Exception {
		
		Event mockEvent = anEvent(NAME, LOCATION, year, month, day, TIME, BEAMERCODE, BEAMERCHECK, PRICE, TOPIC, SPEAKERS);
		
	    Mockito.when(mock.findByDate(expectedFormattedDate))
	    .thenReturn(List.of(mockEvent));
	    
	    performRest("/rest/events/" + dateString);
	    Mockito.verify(mock).findByDate(expectedFormattedDate);
	}
	
	@Test
	public void testGetEventsByDate_emptyList() throws Exception {
		Mockito.when(mock.findByDate(DATE)).thenReturn(new ArrayList<>());
		
		mockMvc.perform(get("/rest/events/18-06-2025"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$").isArray())
		.andExpect(jsonPath("$").isEmpty());
		
		Mockito.verify(mock).findByDate(DATE);
	}
	
	@Test
	public void testGetEventsByDate_noEmptyList() throws Exception {
		Event event1 = anEvent("Test 1", LOCATION, 2025, 6, 18, TIME, BEAMERCODE, BEAMERCHECK, PRICE, TOPIC, SPEAKERS);
		Event event2 = anEvent("Test 2", new Location("A002", 30), 2025, 6, 18, TIME, BEAMERCODE, BEAMERCHECK, 45.0, TOPIC, SPEAKERS);
		List<Event> listEvent = List.of(event1, event2);
		Mockito.when(mock.findByDate(expectedFormattedDate)).thenReturn(listEvent);

		mockMvc.perform(get("/rest/events/18-06-2025"))
		.andDo(print())
		.andExpect(status().isOk())
		.andExpect(jsonPath("$").isArray())
		.andExpect(jsonPath("$").isNotEmpty())
		.andExpect(jsonPath("$[0].id").value(event1.getId()))
		.andExpect(jsonPath("$[0].name").value("Test 1"))
		.andExpect(jsonPath("$[0].date[0]").value(expectedFormattedDate.getYear()))
		.andExpect(jsonPath("$[0].date[1]").value(expectedFormattedDate.getMonthValue()))
		.andExpect(jsonPath("$[0].date[2]").value(expectedFormattedDate.getDayOfMonth()))
		.andExpect(jsonPath("$[0].price").value(PRICE))
		.andExpect(jsonPath("$[0].locationcode.locationcode").value(LOCATION.getLocationcode()))
		.andExpect(jsonPath("$[1].id").value(event2.getId()))
		.andExpect(jsonPath("$[1].name").value("Test 2"))
		.andExpect(jsonPath("$[1].date[0]").value(expectedFormattedDate.getYear()))
		.andExpect(jsonPath("$[1].date[1]").value(expectedFormattedDate.getMonthValue()))
		.andExpect(jsonPath("$[1].date[2]").value(expectedFormattedDate.getDayOfMonth()))
		.andExpect(jsonPath("$[1].price").value(45.0))
		.andExpect(jsonPath("$[1].locationcode.locationcode").value("A002"));
		
		Mockito.verify(mock).findByDate(expectedFormattedDate);
	}
}
