package dk.via.solutec.Controller;

import dk.via.solutec.DTOs.Location.CreateLocationDto;
import dk.via.solutec.DTOs.Location.LocationDto;
import dk.via.solutec.DTOs.Location.UpdateLocationDto;
import dk.via.solutec.Model.Location;
import dk.via.solutec.Service.Location.LocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/location")
@RequiredArgsConstructor
@Tag(name = "Location", description = "Admin: create and remove locations")
public class LocationController {

    private final LocationService locationService;

    @Operation(summary = "Get all locations")
    @GetMapping
    public List<LocationDto> getAll() {
        return locationService.getAllLocations().stream()
                .map(LocationDto::from)
                .toList();
    }

    @Operation(summary = "Create a location")
    @PostMapping
    public ResponseEntity<LocationDto> create(@RequestBody CreateLocationDto request) {
        Location created = locationService.addLocation(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getLocation()).toUri();
        return ResponseEntity.created(location).body(LocationDto.from(created));
    }

    @Operation(summary = "Delete a location")
    @DeleteMapping("/{location}")
    public ResponseEntity<Void> delete(@PathVariable String location) {
        locationService.deleteLocation(location);
        return ResponseEntity.noContent().build();
    }
    @Operation(summary = "Update a location")
    @PutMapping("/{location}")
    public ResponseEntity<Void> update(@PathVariable String location, @RequestBody UpdateLocationDto request) {
        locationService.updateLocation(location, request);
        return ResponseEntity.noContent().build();
    }
}
