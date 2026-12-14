package dk.via.solutec.Service.Location;

import dk.via.solutec.DTOs.Location.CreateLocationDto;
import dk.via.solutec.DTOs.Location.LocationDto;
import dk.via.solutec.DTOs.Location.UpdateLocationDto;
import dk.via.solutec.Model.Location;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Repository.LocationRepository;
import dk.via.solutec.Repository.ProjectRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService{

    private final LocationRepository locationRepository;
    private final ProjectRepository projectRepository;

    @Override
    public List<LocationDto> getAllLocations() {
        return locationRepository.findAll().stream()
                .map(location -> new LocationDto(
                        location.getLocation(),
                        (int) projectRepository.countByLocation(location)))
                .toList();
    }

    @Override
    public Location addLocation(CreateLocationDto request) {
        String name = request.location() == null ? "" : request.location().trim();
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location name is required");
        }

        boolean exists = locationRepository.findAll().stream()
            .anyMatch(l -> l.getLocation().equalsIgnoreCase(name));
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A location with this name already exists");
        }

        Location location = new Location(name);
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

    @Transactional
    public void updateLocation(String currentName, UpdateLocationDto request) {
        Location existing = locationRepository.findAll().stream()
            .filter(l -> l.getLocation().equalsIgnoreCase(currentName))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));

        String newName = request.location() == null ? "" : request.location().trim();
        if (newName.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location name is required");
        }

        boolean nameTaken = locationRepository.findAll().stream()
            .anyMatch(l -> l.getLocation().equalsIgnoreCase(newName)
                && !l.getLocation().equals(existing.getLocation()));
        if (nameTaken) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A location with this name already exists");
        }

        if (newName.equals(existing.getLocation())) {
            locationRepository.save(existing);
        } else {
            Location renamed = locationRepository.save(new Location(newName));
            for (Project project : projectRepository.findAllByLocation(existing)) {
                project.setLocation(renamed);
            }
            projectRepository.flush();
            locationRepository.delete(existing);
        }
    }
}
