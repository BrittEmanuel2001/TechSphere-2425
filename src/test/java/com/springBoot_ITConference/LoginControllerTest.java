package com.springBoot_ITConference;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import domain.MyUser;
import domain.Role;
import repository.UserRepository;
import service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
class LoginControllerTest {

	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private UserService mockUserService;
	@MockitoBean
	private UserRepository mockUserRepo;
	
	private MyUser dummyUser;
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	
	@BeforeEach
    void setupUser() {
        dummyUser = MyUser.builder()
            .username("user@example.com")
            .password(passwordEncoder.encode("12345678"))
            .role(Role.USER)
            .build();

        when(mockUserRepo.findByUsername("user@example.com")).thenReturn(Optional.of(dummyUser));
    }
	
	@ParameterizedTest
	@CsvSource({"/login, login", "/403, error/403"})
	void testGetViews(String url, String expectedViewName) throws Exception {
	    mockMvc.perform(get(url))
	        .andExpect(status().isOk())
	        .andExpect(view().name(expectedViewName));
	}
	
	@Test
	void loginGet() throws Exception {
		mockMvc.perform(get("/login")).
		andExpect(status().isOk()).
		andExpect(view().name("login"));
	}

	@Test
	@WithMockUser(username = "user@example.com", roles = { "USER" })
	void testAccessWithUserRole() throws Exception {
		when(mockUserRepo.findByUsername("user@example.com")).thenReturn(Optional.of(dummyUser));
		when(mockUserService.getFilteredFavoriteEvents(dummyUser, null, null)).thenReturn(List.of());
		when(mockUserService.getRandomRecommendedEvents(null, 3)).thenReturn(List.of());
		
		mockMvc.perform(get("/favorites"))
		.andExpect(view().name("favorites"))
		.andExpect(status().isOk());
	}
	
	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testAccessWithAdminRole() throws Exception {
		mockMvc.perform(get("/management")).
		andExpect(status().isOk()).
		andExpect(view().name("management"));
	}
	
	@Test
	@WithMockUser(username = "user", roles = { "NOT_USER" })
	void testNoAccessFavoritesWithWrongUserRole() throws Exception {
		mockMvc.perform(get("/favorites")).
		andExpect(status().isForbidden());
	}
	
	@Test
	@WithMockUser(username = "admin", roles = { "NOT_USER" })
	void testNoAccessManagementWithWrongUserRole() throws Exception {
		mockMvc.perform(get("/management")).
		andExpect(status().isForbidden());
	}
	
	@Test
    void testCorrectPassword() throws Exception {
        mockMvc.perform(formLogin("/login")
            .user("username", "user@example.com")
            .password("password", "12345678"))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("/conference"));
    }

    @Test
    void testWrongPassword() throws Exception {
        mockMvc.perform(formLogin("/login")
            .user("username", "user@example.com")
            .password("password", "wrongpassword"))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("/login?error"));
    }
}
