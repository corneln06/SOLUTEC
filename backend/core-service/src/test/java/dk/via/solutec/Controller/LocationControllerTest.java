package dk.via.solutec.Controller;

import dk.via.solutec.DTOs.Location.LocationDto;
import dk.via.solutec.Model.Location;
import dk.via.solutec.Service.Location.LocationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LocationController.class)
@AutoConfigureMockMvc(addFilters = false)
class LocationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LocationService locationService;

    @Test
    @DisplayName("LOC_C01 Zero: GET with no locations returns an empty list")
    void getAll_none_returnsEmptyList() throws Exception {
        when(locationService.getAllLocations()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/location"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("LOC_C02 Many: GET returns every location as a DTO")
    void getAll_many_returnsDtos() throws Exception {
        when(locationService.getAllLocations()).thenReturn(List.of(
                new LocationDto("Horsens", 0), new LocationDto("Aarhus", 0)));

        mockMvc.perform(get("/api/v1/location"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].location").value("Horsens"));
    }

    @Test
    @DisplayName("LOC_C03 Interface: POST a new location returns 201 Created")
    void create_valid_returnsCreated() throws Exception {
        when(locationService.addLocation(any())).thenReturn(new Location("Horsens"));

        mockMvc.perform(post("/api/v1/location")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"location\":\"Horsens\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.location").value("Horsens"));
    }

    @Test
    @DisplayName("LOC_C04 Interface: DELETE returns 204 No Content")
    void delete_existing_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/location/Horsens"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("LOC_C05 Exceptions: POST a duplicate location returns 409")
    void create_duplicate_returnsConflict() throws Exception {
        when(locationService.addLocation(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "A location with this name already exists"));

        mockMvc.perform(post("/api/v1/location")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"location\":\"Horsens\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("LOC_C06 Exceptions: DELETE an unknown location returns 404")
    void delete_unknown_returnsNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"))
                .when(locationService).deleteLocation("Nowhere");

        mockMvc.perform(delete("/api/v1/location/Nowhere"))
                .andExpect(status().isNotFound());
    }
}
