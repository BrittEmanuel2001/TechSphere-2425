package service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import domain.Location;
import exception.CustomGenericException;
import exception.LocationAlreadyExistsException;
import repository.LocationRepository;

@Service
public class LocationServiceImpl implements LocationService {

	@Autowired
	private LocationRepository locationRepo;
	
	@Override
	public Location updateExistingLocation(Location updatedLocationData, Long locationId) {
		
		Optional<Location> existingLocationOpt = locationRepo.findById(locationId);
		
		if (existingLocationOpt.isPresent()) {
			Location existingLocation = existingLocationOpt.get();
			
			if(!existingLocation.getLocationcode().equals(updatedLocationData.getLocationcode()))
				checkIfDouble(updatedLocationData);
			
			existingLocation.setCapacity(updatedLocationData.getCapacity());
			existingLocation.setLocationcode(updatedLocationData.getLocationcode());
			return locationRepo.save(existingLocation);
		}
		
		return null;
	}

	@Override
	public Location addLocation(Location location) {
		checkIfDouble(location);
		return locationRepo.save(location);
	}
	
	private void checkIfDouble(Location location) {
		if(locationRepo.existsByLocationcode(location.getLocationcode()))
			throw new LocationAlreadyExistsException(location.getLocationcode());
	}

	@Override
	public int findCapacityById(Long id) {
		
		Location loc = locationRepo.findById(id).get();
		if (loc == null)
			throw new CustomGenericException("404", "Location not found with ID " + id);
		return loc.getCapacity();
	}
}
