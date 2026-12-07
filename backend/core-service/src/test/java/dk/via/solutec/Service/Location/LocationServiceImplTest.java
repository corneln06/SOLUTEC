package dk.via.solutec.Service.Location;

import dk.via.solutec.DTOs.Location.CreateLocationDto;
import dk.via.solutec.Model.Location;
import dk.via.solutec.Repository.LocationRepository;
import dk.via.solutec.Repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationServiceImplTest {

    @Mock
    private LocationRepository locationRepository;
    private ProjectRepository projectRepository;
    private LocationServiceImpl locationService;

    @BeforeEach
    void setUp() {
        locationService = new LocationServiceImpl(locationRepository, projectRepository);
    }

    private void saveReturnsWhatItGets() {
        when(locationRepository.save(any(Location.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private HttpStatusCode statusOf(Executable action) {
        return assertThrows(ResponseStatusException.class, action).getStatusCode();
    }

    @Test
    @DisplayName("LOC_S01 Zero: no locations gives an empty list")
    void getAllLocations_none_returnsEmptyList() {
        when(locationRepository.findAll()).thenReturn(List.of());

        assertTrue(locationService.getAllLocations().isEmpty());
    }

    @Test
    @DisplayName("LOC_S02 Zero: an empty location name is rejected")
    void addLocation_emptyName_returnsBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> locationService.addLocation(new CreateLocationDto(""))));
        verify(locationRepository, never()).save(any(Location.class));
    }

    @Test
    @DisplayName("LOC_S03 One: a new location is saved")
    void addLocation_valid_savesIt() {
        when(locationRepository.existsByLocation("Horsens")).thenReturn(false);
        saveReturnsWhatItGets();

        Location created = locationService.addLocation(new CreateLocationDto("Horsens"));

        assertEquals("Horsens", created.getLocation());
        verify(locationRepository).save(any(Location.class));
    }

    @Test
    @DisplayName("LOC_S04 One: an existing location is deleted")
    void deleteLocation_existing_deletesIt() {
        when(locationRepository.existsById("Horsens")).thenReturn(true);

        locationService.deleteLocation("Horsens");

        verify(locationRepository).deleteById("Horsens");
    }

    @Test
    @DisplayName("LOC_S05 Many: all locations are returned")
    void getAllLocations_many_returnsAll() {
        when(locationRepository.findAll()).thenReturn(List.of(
                new Location("Horsens"), new Location("Aarhus"), new Location("Vejle")));

        assertEquals(3, locationService.getAllLocations().size());
    }

    @Test
    @DisplayName("LOC_S06 Boundary: a location name with only spaces is rejected")
    void addLocation_blankName_returnsBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> locationService.addLocation(new CreateLocationDto("   "))));
    }

    @Test
    @DisplayName("LOC_S07 Boundary: a one-letter location name is accepted")
    void addLocation_oneLetter_isAccepted() {
        when(locationRepository.existsByLocation("A")).thenReturn(false);
        saveReturnsWhatItGets();

        assertEquals("A", locationService.addLocation(new CreateLocationDto("A")).getLocation());
    }

    @Test
    @DisplayName("LOC_S08 Exceptions: a location that already exists gives 409")
    void addLocation_duplicate_returnsConflict() {
        when(locationRepository.existsByLocation("Horsens")).thenReturn(true);

        assertEquals(HttpStatus.CONFLICT, statusOf(() -> locationService.addLocation(new CreateLocationDto("Horsens"))));
        verify(locationRepository, never()).save(any(Location.class));
    }

    @Test
    @DisplayName("LOC_S09 Exceptions: deleting an unknown location gives 404")
    void deleteLocation_unknown_returnsNotFound() {
        when(locationRepository.existsById("Nowhere")).thenReturn(false);

        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> locationService.deleteLocation("Nowhere")));
        verify(locationRepository, never()).deleteById(anyString());
    }
}
