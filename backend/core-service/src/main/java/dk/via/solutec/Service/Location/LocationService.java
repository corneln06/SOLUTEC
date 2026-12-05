package dk.via.solutec.Service.Location;

import dk.via.solutec.DTOs.Location.CreateLocationDto;
import dk.via.solutec.DTOs.Location.LocationDto;
import dk.via.solutec.DTOs.Location.UpdateLocationDto;
import dk.via.solutec.Model.Location;

import java.util.List;

public interface LocationService {

    List<LocationDto> getAllLocations();
    Location addLocation(CreateLocationDto location);
    void updateLocation(String currentName, UpdateLocationDto request);
    void deleteLocation(String location);
}