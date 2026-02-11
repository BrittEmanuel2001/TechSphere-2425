package com.springBoot_ITConference;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import domain.Event;
import domain.MyUser;
import domain.Role;
import repository.UserRepository;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;

@ControllerAdvice
public class GlobalControllerAdvice {
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
    private MessageSource messageSource;

	@ModelAttribute("username")
    public String populateUsername(Authentication authentication) {
        return (authentication != null) ? authentication.getName() : null;
    }
	
	@ModelAttribute("role")
	public String populateRoles(Authentication authentication) {
		if (authentication == null) return null;
		
		for (GrantedAuthority authority : authentication.getAuthorities()) {
	        String auth = authority.getAuthority();
	        if (auth.startsWith("ROLE_")) {
	            String roleName = auth.replace("ROLE_", "");
	            try {
	                Role role = Role.valueOf(roleName);
	                return role.getRoleDisplay();
	            } catch (IllegalArgumentException e) {
	                return "";
	            }
	        }
		}
		
		return "";
	}
	
	@ModelAttribute("favoriteEvents")
    public Set<Event> populateFavorites(Authentication authentication) {
		
		if (authentication == null) return Collections.emptySet();
		String username = authentication.getName();
		return userRepo.findByUsername(username)
				.map(MyUser::getFavoriteEvents)
				.orElse(Collections.emptySet());
    }
	
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleTypeMismatch(MethodArgumentTypeMismatchException ex, Model model, Locale locale) {
		String msg = messageSource.getMessage("error.invalid.id", new Object[] {ex.getValue()}, locale);
        model.addAttribute("errCode", "400");
        model.addAttribute("errMsg", msg);
        return "error/generic_error";
    }
}
