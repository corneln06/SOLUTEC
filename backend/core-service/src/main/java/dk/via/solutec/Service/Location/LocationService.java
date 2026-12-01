package dk.via.solutec.Service.Location;

import dk.via.solutec.DTOs.Location.CreateLocationDto;
import dk.via.solutec.Model.Location;

import java.util.List;

public interface LocationService {

    List<Location> getAllLocations();
    Location addLocation(CreateLocationDto location);
    void deleteLocation(String location);
}
