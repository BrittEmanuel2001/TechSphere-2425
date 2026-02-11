package service;

import domain.Location;

public interface LocationService {
	Location updateExistingLocation(Location updatedLocationData, Long locationId);
	Location addLocation(Location location);
	int findCapacityById(Long id);
}
