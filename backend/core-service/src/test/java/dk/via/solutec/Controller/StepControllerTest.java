package dk.via.solutec.Controller;

import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import dk.via.solutec.Model.Step;
import dk.via.solutec.Service.Step.StepService;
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

@WebMvcTest(StepController.class)
@AutoConfigureMockMvc(addFilters = false)
class StepControllerTest {

    private static final String STEP_JSON =
            "{\"title\":\"Order panels\",\"description\":\"Order from provider\",\"stage\":\"BUILDING\",\"roleAssigned\":\"WORKSHOP\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StepService stepService;

    private Step orderPanels() {
        Step step = new Step("Order panels", "Order from provider", false, StageStatus.BUILDING, Role.WORKSHOP, null, List.of(), null);
        step.setId(4L);
        return step;
    }

    @Test
    @DisplayName("STP_C01 Zero: GET with no steps returns an empty list")
    void getAll_none_returnsEmptyList() throws Exception {
        when(stepService.getAllSteps()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/steps"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("STP_C02 One: GET by id returns the step with its stage and role")
    void getById_existing_returnsStep() throws Exception {
        when(stepService.getStepById(4L)).thenReturn(orderPanels());

        mockMvc.perform(get("/api/v1/steps/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Order panels"))
                .andExpect(jsonPath("$.stage").value("BUILDING"))
                .andExpect(jsonPath("$.roleAssigned").value("WORKSHOP"));
    }

    @Test
    @DisplayName("STP_C03 Interface: POST a new step returns 201 Created")
    void create_valid_returnsCreated() throws Exception {
        when(stepService.addStep(any())).thenReturn(orderPanels());

        mockMvc.perform(post("/api/v1/steps")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(STEP_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4));
    }

    @Test
    @DisplayName("STP_C04 Interface: PUT returns the updated step")
    void update_existing_returnsStep() throws Exception {
        when(stepService.updateStep(any(), any())).thenReturn(orderPanels());

        mockMvc.perform(put("/api/v1/steps/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(STEP_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Order panels"));
    }

    @Test
    @DisplayName("STP_C05 Exceptions: POST a duplicate step returns 409")
    void create_duplicate_returnsConflict() throws Exception {
        when(stepService.addStep(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "A step with this name already exists"));

        mockMvc.perform(post("/api/v1/steps")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(STEP_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("STP_C06 Exceptions: DELETE an unknown step returns 404")
    void delete_unknown_returnsNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Step not found"))
                .when(stepService).deleteStep(99L);

        mockMvc.perform(delete("/api/v1/steps/99"))
                .andExpect(status().isNotFound());
    }
}
