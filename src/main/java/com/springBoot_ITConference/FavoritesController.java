package com.springBoot_ITConference;


import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import domain.Topic;
import exception.CustomGenericException;
import domain.MyUser;
import repository.UserRepository;
import service.UserService;

@Controller
public class FavoritesController {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private UserRepository userRepo;
	
	private MyUser user;

	@GetMapping(value = "/favorites")
	public String listFavorites(
			@RequestParam(required = false) Topic eventFilterTopic,
			@RequestParam(required = false) String eventFilterPrice,
			Model model, Principal principal) {
		
		user = userRepo.findByUsername(principal.getName()).get();
		model.addAttribute("eventList", userService.getFilteredFavoriteEvents(user, eventFilterTopic, eventFilterPrice));
		model.addAttribute("eventFilterTopic", eventFilterTopic);
		model.addAttribute("eventFilterPrice", eventFilterPrice);
		model.addAttribute("topics", Topic.values());
		model.addAttribute("maxEvents", MyUser.MAX_FAVORITES);
		model.addAttribute("randomEvents", userService.getRandomRecommendedEvents(user, 3));
		model.addAttribute("page", "favorites");
		
		return "favorites";
	}
	
	@PostMapping("/favorites/favorite")
    public String toggleFavorite(@RequestParam Long id, @RequestHeader(required = false) String referer, Principal principal) {
		userRepo.findByUsername(principal.getName()).ifPresent(user -> {
            userService.toggleFavoriteEvent(user, id);
        });
    	return "redirect:" + (referer != null ? referer : "/conference");
    }
	
	@ExceptionHandler(CustomGenericException.class)
    public ModelAndView handleCustomException(CustomGenericException ex) {
        ModelAndView model = new ModelAndView("error/generic_error");
        model.addObject("errCode", ex.getErrCode());
        model.addObject("errMsg", ex.getErrMsg());
        return model;
    }
}
