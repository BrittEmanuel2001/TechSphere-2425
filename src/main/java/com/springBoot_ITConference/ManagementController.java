package com.springBoot_ITConference;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import domain.Location;
import domain.Speaker;
import exception.CustomGenericException;
import jakarta.validation.Valid;
import repository.LocationRepository;
import repository.SpeakerRepository;
import service.LocationService;
import service.SpeakerService;

@Controller
public class ManagementController {
	
	@Autowired
	private SpeakerService speakerService;
	@Autowired
	private LocationService locationService;
	@Autowired
	private SpeakerRepository speakerRepo;
	@Autowired
	private LocationRepository locationRepo;
	
	@GetMapping(value = "/management")
	public String listManagement(Model model) {
		
		model.addAttribute("speakerList", speakerRepo.findAll());
		model.addAttribute("locationList", locationRepo.findAll());
		model.addAttribute("page", "management");
		return "management";
	}
	
	
	// SPEAKER MANAGEMENT
	// ==================
	
	@GetMapping("/management/speaker/editOrAdd")
	public String openSpeakerForm(@RequestParam(required = false) Long id, Model model) {
		
		Speaker speaker = (id != null && id != -1) 
			    ? speakerRepo.findById(id).orElse(null) 
			    : new Speaker();
		
		if (speaker == null && id != -1) return "redirect:/error/404";
		
		model.addAttribute("speaker", speaker);
		model.addAttribute("speakerId", id);
	    return "editOrAddSpeaker";
	}
	
	@PostMapping("/management/speaker/editOrAdd")
	public String addOrEditSpeaker(
			@Valid Speaker speaker,
			BindingResult result,
			@RequestParam(required = false, defaultValue = "-1") Long speakerId,
			Model model,
			RedirectAttributes ra) {
		
		if (result.hasErrors()) {
	        model.addAttribute("speakerId", speakerId);
	        return "editOrAddSpeaker";
		}
		
		String change;
		if (speakerId != null && speakerId != -1) {
			speakerService.updateExistingSpeaker(speaker, speakerId);
			change = "management.location.updated";
		}
		else {
			speakerService.addSpeaker(speaker);
			change = "management.location.added";
		}
		
		ra.addFlashAttribute("newFirstname", speaker.getFirstname());
		ra.addFlashAttribute("newLastname", speaker.getLastname());
		ra.addFlashAttribute("change", change);
		
	    return "redirect:/management";
	}
	
	
	// LOCATION MANAGEMENT
	// ===================
	@GetMapping("/management/location/editOrAdd")
	public String openLocationForm(@RequestParam(required = false) Long id, Model model) {
		
		Location location = (id != null && id != -1) 
			    ? locationRepo.findById(id).orElse(null) 
			    : new Location();
		
		if (location == null && id != -1) return "redirect:/error/404";
		
		model.addAttribute("location", location);
		model.addAttribute("locationId", id);
	    return "editOrAddLocation";
	}
	
	@PostMapping("/management/location/editOrAdd")
	public String addOrEditLocation(
			@Valid Location location,
			BindingResult result,
			@RequestParam(required = false, defaultValue = "-1") Long locationId,
			Model model,
			RedirectAttributes ra) {
		
		if (result.hasErrors()) {
	        model.addAttribute("locationId", locationId);
	        return "editOrAddLocation";
		}
		
		String change;
		if (locationId != null && locationId != -1) {
			locationService.updateExistingLocation(location, locationId);
			change = "management.location.updated";
		}
		else {
			locationService.addLocation(location);
			change = "management.location.added";
		}
	    
	    ra.addFlashAttribute("newLocationCode", location.getLocationcode());
	    ra.addFlashAttribute("newCapacity", location.getCapacity());
	    ra.addFlashAttribute("change", change);
	    
	    return "redirect:/management";
	}
	
	@ExceptionHandler(CustomGenericException.class)
    public ModelAndView handleCustomException(CustomGenericException ex) {
        ModelAndView model = new ModelAndView("error/generic_error");
        model.addObject("errCode", ex.getErrCode());
        model.addObject("errMsg", ex.getErrMsg());
        return model;
    }
}
