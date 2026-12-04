package dk.via.solutec.Controller;

import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.Model.Employee.Surveyor;
import dk.via.solutec.Service.Employee.EmployeeService;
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

@WebMvcTest({EmployeeController.class, AuthController.class})
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    private Employee anna() {
        Employee anna = new Surveyor("anna", "password123");
        anna.setId(5L);
        return anna;
    }

    @Test
    @DisplayName("EMP_C01 Zero: GET with no employees returns an empty list")
    void getAll_noEmployees_returnsEmptyList() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("EMP_C02 One: GET returns the employee and never the password")
    void getAll_oneEmployee_hidesPassword() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(anna()));

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userName").value("anna"))
                .andExpect(jsonPath("$[0].role").value("SURVEYOR"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    @DisplayName("EMP_C03 Interface: POST a valid employee returns 201 Created")
    void create_validEmployee_returnsCreated() throws Exception {
        when(employeeService.addEmployee(any())).thenReturn(anna());

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\":\"anna\",\"password\":\"password123\",\"role\":\"SURVEYOR\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    @DisplayName("EMP_C04 Interface: DELETE returns 204 No Content")
    void delete_existing_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/employees/5"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("EMP_C05 Exceptions: POST with a taken username returns 409")
    void create_takenUserName_returnsConflict() throws Exception {
        when(employeeService.addEmployee(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "This username is already taken"));

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\":\"anna\",\"password\":\"password123\",\"role\":\"SURVEYOR\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("EMP_C06 Exceptions: DELETE an unknown employee returns 404")
    void delete_unknown_returnsNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"))
                .when(employeeService).deleteEmployee(99L);

        mockMvc.perform(delete("/api/v1/employees/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("AUTH_C01 One: login with the right password returns the employee")
    void login_correct_returnsEmployee() throws Exception {
        when(employeeService.login(any())).thenReturn(anna());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\":\"anna\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("SURVEYOR"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("AUTH_C02 Exceptions: login with a wrong password returns 401")
    void login_wrongPassword_returnsUnauthorized() throws Exception {
        when(employeeService.login(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\":\"anna\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }
}
