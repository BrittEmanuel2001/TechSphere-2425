package com.springBoot_ITConference;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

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

import domain.Location;
import exception.CustomGenericException;
import service.LocationService;

@SpringBootTest
class LocationRestControllerTest {
	
	@Mock
	private LocationService mock;
	private LocationRestController controller;
	private MockMvc mockMvc;
	
	private int expectedCapacity;
	
	@BeforeEach
	public void before() {
		MockitoAnnotations.openMocks(this);
		controller = new LocationRestController();
		mockMvc = standaloneSetup(controller).build();
		ReflectionTestUtils.setField(controller, "locationService", mock);
	}
	
	private Location aLocation(String locationcode, int capacity) {
		Location loc = new Location(locationcode, capacity);
		expectedCapacity = capacity;
		return loc;
	}
	
	private void performRest(String uri) throws Exception {
		mockMvc.perform(get(uri))
		.andExpect(status().isOk())
		.andExpect(content().string(String.valueOf(expectedCapacity)));
	}

	@ParameterizedTest
	@CsvSource(value = {
		"A001\t10",
		"C005\t50",
		"X152\t16",
		"B187\t40"
	}, delimiter = '\t')
	public void testGetLocationCapacity_isOk(String locationcode, int capacity) throws Exception {
		Location location = aLocation(locationcode, capacity);
		Mockito.when(mock.findCapacityById(location.getId()))
		.thenReturn(expectedCapacity);
		
		performRest("/rest/locations/" + location.getId() + "/capacity");
		Mockito.verify(mock).findCapacityById(location.getId());
	}
	
	@Test
	public void testGetLocationCapacity_notFound() throws Exception {
		Long ID = 0L;
		
		Mockito.when(mock.findCapacityById(ID))
		.thenThrow(new CustomGenericException("404", "Location not found with ID " + ID));
		
		Exception exception = assertThrows(Exception.class, () -> {
			mockMvc.perform(get("/rest/locations/" + ID + "/capacity"))
			.andReturn();
	    });
		assertTrue(exception.getCause() instanceof CustomGenericException);
		Mockito.verify(mock).findCapacityById(ID);
	}
}