package dk.via.solutec.Controller;

import dk.via.solutec.Model.Provider;
import dk.via.solutec.Service.Provider.ProviderService;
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

@WebMvcTest(ProviderController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProviderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProviderService providerService;

    @Test
    @DisplayName("PRV_C01 Zero: GET with no providers returns an empty list")
    void getAll_none_returnsEmptyList() throws Exception {
        when(providerService.getAllProviders()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/provider"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("PRV_C02 Many: GET returns every provider as a DTO")
    void getAll_many_returnsDtos() throws Exception {
        when(providerService.getAllProviders()).thenReturn(List.of(new Provider("SolarParts"), new Provider("SteelCo")));

        mockMvc.perform(get("/api/v1/provider"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].provider").value("SolarParts"));
    }

    @Test
    @DisplayName("PRV_C03 Interface: POST a new provider returns 201 Created")
    void create_valid_returnsCreated() throws Exception {
        when(providerService.addProvider(any())).thenReturn(new Provider("SolarParts"));

        mockMvc.perform(post("/api/v1/provider")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"SolarParts\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.provider").value("SolarParts"));
    }

    @Test
    @DisplayName("PRV_C04 Exceptions: POST a duplicate provider returns 409")
    void create_duplicate_returnsConflict() throws Exception {
        when(providerService.addProvider(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "A provider with this name already exists"));

        mockMvc.perform(post("/api/v1/provider")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"SolarParts\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("PRV_C05 Exceptions: DELETE an unknown provider returns 404")
    void delete_unknown_returnsNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"))
                .when(providerService).deleteProvider("Nobody");

        mockMvc.perform(delete("/api/v1/provider/Nobody"))
                .andExpect(status().isNotFound());
    }
}
