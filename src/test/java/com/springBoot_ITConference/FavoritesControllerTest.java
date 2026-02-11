package com.springBoot_ITConference;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import domain.MyUser;
import domain.Role;
import repository.UserRepository;
import service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
class FavoritesControllerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private UserService mockUserService;
	@MockitoBean
	private UserRepository mockUserRepo;
	
	private MyUser dummyUser;

    @BeforeEach
    void setup() {
        dummyUser = MyUser.builder()
            .username("user@example.com")
            .password("kaas")
            .role(Role.USER)
            .build();

        when(mockUserRepo.findByUsername("user@example.com")).thenReturn(Optional.of(dummyUser));
    }

	@Test
	@WithMockUser(username = "user@example.com", roles = { "USER" })
	public void testGetFavoritesListAsUserRequest() throws Exception {
		
	    when(mockUserService.getFilteredFavoriteEvents(dummyUser, null, null)).thenReturn(List.of());
		when(mockUserService.getRandomRecommendedEvents(null, 3)).thenReturn(List.of());
		
		mockMvc.perform(get("/favorites"))
		.andExpect(view().name("favorites"))
		.andExpect(status().isOk())
		.andExpect(model().attributeExists("eventList"))
        .andExpect(model().attributeExists("topics"))
        .andExpect(model().attributeExists("maxEvents"))
        .andExpect(model().attributeExists("page"))
        .andExpect(model().attributeExists("randomEvents"));
	}
	
	@Test
	@WithMockUser(username = "admin@example.com", roles = { "ADMIN" })
	public void testGetFavoritesListAsAdminRequest() throws Exception {
		mockMvc.perform(get("/favorites"))
		.andExpect(status().isForbidden());
	}
	
	@Test
	public void testGetFavoritesListNotLoggedInRequest() throws Exception {
		mockMvc.perform(get("/favorites"))
		.andExpect(status().is3xxRedirection())
	    .andExpect(redirectedUrl("http://localhost/login"));
	}
	
	@Test
	@WithMockUser(username = "user@example.com", roles = { "USER" })
	public void testPostRequestAddFavorite() throws Exception {
		doNothing().when(mockUserService).toggleFavoriteEvent(dummyUser, 1L);
		
		mockMvc.perform(post("/favorites/favorite")
		.param("id", "1")
		.header("Referer", "/favorites")
		.with(csrf()))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("/favorites"));
	}
}
