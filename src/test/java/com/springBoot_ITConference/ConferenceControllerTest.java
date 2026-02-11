package com.springBoot_ITConference;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import service.ConferenceService;

@SpringBootTest
@AutoConfigureMockMvc
class ConferenceControllerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private ConferenceService mockService;
	
	private final byte[] dummyImage = {8, 7, 6, 5, 4, 3, 2, 1};

	@Test
	public void testGetEventsListRequest() throws Exception {
		
		mockMvc.perform(get("/conference"))
		.andExpect(view().name("conference"))
		.andExpect(status().isOk())
		.andExpect(model().attributeExists("eventList"))
        .andExpect(model().attributeExists("topics"))
        .andExpect(model().attributeExists("page"))
        .andExpect(model().attributeExists("maxEvents"));
	}
	
	@Test
	public void testGetEventImageJpeg() throws Exception {
		
		// Aanmaken fake image
		ResponseEntity<byte[]> expectedImage = ResponseEntity
		.ok()
		.header(HttpHeaders.CONTENT_TYPE, "image/jpeg")
		.body(dummyImage);
		
		// Verwachte uitkomst definiëren
	    when(mockService.getEventimage(123L)).thenReturn(expectedImage);

	    // Testen op correct resultaat
	    mockMvc.perform(get("/conference/images/123"))
	    .andExpect(status().isOk())
	    .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/jpeg"))
	    .andExpect(content().bytes(dummyImage));
	}
	
	@Test
	public void testGetEventImagePng() throws Exception {
		
		// Aanmaken fake image
		ResponseEntity<byte[]> expectedImage = ResponseEntity
		.ok()
		.header(HttpHeaders.CONTENT_TYPE, "image/png")
		.body(dummyImage);
		
		// Verwachte uitkomst definiëren
	    when(mockService.getEventimage(123L)).thenReturn(expectedImage);

	    // Testen op correct resultaat
	    mockMvc.perform(get("/conference/images/123"))
	    .andExpect(status().isOk())
	    .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"))
	    .andExpect(content().bytes(dummyImage));
	}
}
