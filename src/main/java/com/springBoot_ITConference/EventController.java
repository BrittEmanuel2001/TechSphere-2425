package com.springBoot_ITConference;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.security.Principal;
import java.util.Optional;

import domain.Event;
import domain.Topic;
import exception.CustomGenericException;
import domain.MyUser;
import jakarta.validation.Valid;
import repository.EventRepository;
import repository.LocationRepository;
import repository.SpeakerRepository;
import repository.UserRepository;
import service.EventService;
import service.UserService;

@Controller
public class EventController {
	
	@Autowired
	private UserService userService;
	@Autowired
	private EventService eventService;
	
	@Autowired
	private EventRepository eventRepo;
	@Autowired
	private LocationRepository locationRepo;
	@Autowired
	private SpeakerRepository speakerRepo;
	@Autowired
	private UserRepository userRepo;
	
	@GetMapping(value = "/event/{id}")
	public String eventDetails(Model model, @PathVariable Long id, Principal principal) {
		
	    return eventRepo.findById(id)
	        .map(event -> {
	            model.addAttribute("event", event);
	            model.addAttribute("topics", Topic.values());
	            model.addAttribute("maxEvents", MyUser.MAX_FAVORITES);
	            
	            if (principal != null) {
	                userRepo.findByUsername(principal.getName()).ifPresent(user ->
	                    model.addAttribute("randomEvents",
	                        userService.getRandomRecommendedEvents(user, 3))
	                );
	            } else {
	                model.addAttribute("randomEvents", userService.getRandomRecommendedEvents(null, 3));
	            }
	            
	            return "event";
	        })
	        .orElse("redirect:/error/404");
	}
	
	@GetMapping("/event/editOrAdd")
	public String openEventForm(@RequestParam(required = false) Long id, Model model) {
		
	    Event event;
	    
	    if (id != null) {
	    	Optional<Event> optionalEvent = eventRepo.findById(id);
	        if (optionalEvent.isEmpty()) return "redirect:/error/404";
	        event = optionalEvent.get();
	    } else {
	        event = new Event();
	    }
	    
	    model.addAttribute("event", event);
	    model.addAttribute("topics", Topic.values());
	    model.addAttribute("allSpeakers", speakerRepo.findAll());
	    model.addAttribute("allLocations", locationRepo.findAll());
	    model.addAttribute("eventId", id);
	    return "editOrAddEvent";
	}
	
	@PostMapping("/event/editOrAdd")
    public String addOrEditEvent(
    		@Valid Event event, 
    		BindingResult result, 
    		Model model, 
    		@RequestParam(required = false, defaultValue = "-1") Long eventId,
    		@RequestParam(required = false) MultipartFile image,
    		Principal principal) {
		
		event.getSpeakers().removeIf(s -> s == null);
		
		if (result.hasErrors()) {
			model.addAttribute("topics", Topic.values());
	        model.addAttribute("allSpeakers", speakerRepo.findAll());
	        model.addAttribute("allLocations", locationRepo.findAll());
	        model.addAttribute("eventId", eventId);
	        return "editOrAddEvent";
		}
		
		if (eventId != null && eventId != -1) {
		    Event updated = eventService.updateExistingEvent(event, image, eventId);
		    if (updated != null) return "redirect:/event/" + updated.getId();
		}
		
		eventService.handleEventImageUpload(image, event);
		eventService.addEvent(event);
        
        Event latest = eventRepo.findTopByOrderByIdDesc();
        if (latest != null) return "redirect:/event/" + latest.getId();
        return "redirect:/conference";
    }
	
	@ExceptionHandler(CustomGenericException.class)
    public ModelAndView handleCustomException(CustomGenericException ex) {
        ModelAndView model = new ModelAndView("error/generic_error");
        model.addObject("errCode", ex.getErrCode());
        model.addObject("errMsg", ex.getErrMsg());
        return model;
    }
}
