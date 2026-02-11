package com.springBoot_ITConference;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import service.LocationService;

@RestController
@RequestMapping(value = "/rest")
public class LocationRestController {
	
	@Autowired
	private LocationService locationService;
	
	@GetMapping(value = "/locations/{id}/capacity") 
	public int getLocationCapacity(@PathVariable Long id){
		return locationService.findCapacityById(id);
	}
}
