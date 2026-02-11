package com.springBoot_ITConference;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import domain.Topic;
import exception.CustomGenericException;
import domain.MyUser;
import service.ConferenceService;

@Controller
public class ConferenceController {

	@Autowired
	private ConferenceService conferenceService;
	
	@GetMapping(value = "/conference")
	public String listConference(
			@RequestParam(required = false) Topic eventFilterTopic,
			@RequestParam(required = false) String eventFilterPrice,
			Model model) {
		
		model.addAttribute("eventList", conferenceService.getFilteredEvents(eventFilterTopic, eventFilterPrice));
		model.addAttribute("eventFilterTopic", eventFilterTopic);
		model.addAttribute("eventFilterPrice", eventFilterPrice);
		model.addAttribute("topics", Topic.values());	
		model.addAttribute("maxEvents", MyUser.MAX_FAVORITES);
		model.addAttribute("page", "home");
		
		return "conference";
	}
	
	@GetMapping("/conference/images/{id}")
    public ResponseEntity<byte[]> getEventImage(@PathVariable Long id) {
        return conferenceService.getEventimage(id);
    }
    
    @ExceptionHandler(CustomGenericException.class)
    public ModelAndView handleCustomException(CustomGenericException ex) {
        ModelAndView model = new ModelAndView("error/generic_error");
        model.addObject("errCode", ex.getErrCode());
        model.addObject("errMsg", ex.getErrMsg());
        return model;
    }
}
