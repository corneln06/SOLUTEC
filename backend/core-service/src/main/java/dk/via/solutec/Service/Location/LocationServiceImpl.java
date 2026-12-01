package dk.via.solutec.Service.Location;

import dk.via.solutec.DTOs.Location.CreateLocationDto;
import dk.via.solutec.Model.Location;
import dk.via.solutec.Repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService{

    private final LocationRepository locationRepository;

    @Override
    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }

    @Override
    public Location addLocation(CreateLocationDto request) {
        if (isBlank(request.location())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location name is required");
        }

        if (locationRepository.existsByLocation(request.location())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A location with this name already exists");
        }
        Location location = new Location(request.location());
        return locationRepository.save(location);

    }

    @Override
    public void deleteLocation(String location) {
        if (!locationRepository.existsById(location)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found");
        }
        locationRepository.deleteById(location);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
