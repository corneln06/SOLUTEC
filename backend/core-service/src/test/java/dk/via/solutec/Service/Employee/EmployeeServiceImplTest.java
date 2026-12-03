package dk.via.solutec.Service.Employee;

import dk.via.solutec.DTOs.EmployeeRequest;
import dk.via.solutec.DTOs.LoginRequest;
import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.Model.Employee.EmployeeFactory;
import dk.via.solutec.Model.Employee.Surveyor;
import dk.via.solutec.Model.Employee.Workshop;
import dk.via.solutec.Model.Role;
import dk.via.solutec.Repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeServiceImpl(employeeRepository);
    }

    private Employee employee(Long id, Role role, String userName, String password) {
        Employee employee = EmployeeFactory.create(role, userName, password);
        employee.setId(id);
        return employee;
    }

    private void saveReturnsWhatItGets() {
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private HttpStatusCode statusOf(Executable action) {
        return assertThrows(ResponseStatusException.class, action).getStatusCode();
    }

    @Test
    @DisplayName("EMP_S01 Zero: no employees gives an empty list")
    void getAllEmployees_noEmployees_returnsEmptyList() {
        when(employeeRepository.findAll()).thenReturn(List.of());

        assertTrue(employeeService.getAllEmployees().isEmpty());
    }

    @Test
    @DisplayName("EMP_S02 Zero: an empty username is rejected")
    void addEmployee_emptyUserName_returnsBadRequest() {
        EmployeeRequest request = new EmployeeRequest("", "password123", Role.SURVEYOR);

        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> employeeService.addEmployee(request)));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    @DisplayName("EMP_S03 Zero: an empty password is rejected when creating")
    void addEmployee_emptyPassword_returnsBadRequest() {
        EmployeeRequest request = new EmployeeRequest("anna", "", Role.SURVEYOR);

        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> employeeService.addEmployee(request)));
    }

    @Test
    @DisplayName("EMP_S04 Zero: an empty password when editing keeps the old password")
    void updateEmployee_emptyPassword_keepsOldPassword() {
        Employee existing = employee(1L, Role.SURVEYOR, "anna", "oldPassword1");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findByUserName("anna")).thenReturn(Optional.of(existing));
        saveReturnsWhatItGets();

        Employee updated = employeeService.updateEmployee(1L, new EmployeeRequest("anna", "", Role.SURVEYOR));

        assertEquals("oldPassword1", updated.getPassword());
    }

    @Test
    @DisplayName("EMP_S05 One: one employee in the database is returned")
    void getAllEmployees_oneEmployee_returnsIt() {
        Employee anna = employee(1L, Role.SURVEYOR, "anna", "password123");
        when(employeeRepository.findAll()).thenReturn(List.of(anna));

        List<Employee> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
        assertSame(anna, result.get(0));
    }

    @Test
    @DisplayName("EMP_S06 One: a valid surveyor is created and saved")
    void addEmployee_validSurveyor_savesSurveyor() {
        when(employeeRepository.existsByUserName("anna")).thenReturn(false);
        saveReturnsWhatItGets();

        Employee created = employeeService.addEmployee(new EmployeeRequest("anna", "password123", Role.SURVEYOR));

        assertInstanceOf(Surveyor.class, created);
        assertEquals("anna", created.getUserName());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("EMP_S07 One: an existing employee is found by id")
    void getEmployeeById_existing_returnsIt() {
        Employee anna = employee(1L, Role.SURVEYOR, "anna", "password123");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(anna));

        assertSame(anna, employeeService.getEmployeeById(1L));
    }

    @Test
    @DisplayName("EMP_S08 One: login with the right username and password returns the employee")
    void login_correctPassword_returnsEmployee() {
        Employee anna = employee(1L, Role.SURVEYOR, "anna", "password123");
        when(employeeRepository.findByUserName("anna")).thenReturn(Optional.of(anna));

        Employee loggedIn = employeeService.login(new LoginRequest("anna", "password123"));

        assertSame(anna, loggedIn);
    }

    @Test
    @DisplayName("EMP_S09 One: an existing employee is deleted")
    void deleteEmployee_existing_deletesIt() {
        when(employeeRepository.existsById(1L)).thenReturn(true);

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).deleteById(1L);
    }

    @Test
    @DisplayName("EMP_S10 Many: all employees of different roles are returned")
    void getAllEmployees_threeEmployees_returnsAll() {
        when(employeeRepository.findAll()).thenReturn(List.of(
                employee(1L, Role.ADMIN, "boss", "password123"),
                employee(2L, Role.SURVEYOR, "anna", "password123"),
                employee(3L, Role.WORKSHOP, "bob", "password123")));

        List<Role> roles = employeeService.getAllEmployees().stream().map(Employee::getRole).toList();

        assertEquals(List.of(Role.ADMIN, Role.SURVEYOR, Role.WORKSHOP), roles);
    }

    @Test
    @DisplayName("EMP_S11 Many: two employees with different usernames are both saved")
    void addEmployee_twoEmployees_bothSaved() {
        when(employeeRepository.existsByUserName(anyString())).thenReturn(false);
        saveReturnsWhatItGets();

        employeeService.addEmployee(new EmployeeRequest("anna", "password123", Role.SURVEYOR));
        employeeService.addEmployee(new EmployeeRequest("bob", "password123", Role.WORKSHOP));

        verify(employeeRepository, times(2)).save(any(Employee.class));
    }

    @Test
    @DisplayName("EMP_S12 Boundary: a password with 7 characters is rejected")
    void addEmployee_sevenCharacterPassword_returnsBadRequest() {
        EmployeeRequest request = new EmployeeRequest("anna", "1234567", Role.SURVEYOR);

        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> employeeService.addEmployee(request)));
    }

    @Test
    @DisplayName("EMP_S13 Boundary: a password with exactly 8 characters is accepted")
    void addEmployee_eightCharacterPassword_isAccepted() {
        when(employeeRepository.existsByUserName("anna")).thenReturn(false);
        saveReturnsWhatItGets();

        Employee created = employeeService.addEmployee(new EmployeeRequest("anna", "12345678", Role.SURVEYOR));

        assertEquals("12345678", created.getPassword());
    }

    @Test
    @DisplayName("EMP_S14 Boundary: a username with only spaces is rejected")
    void addEmployee_blankUserName_returnsBadRequest() {
        EmployeeRequest request = new EmployeeRequest("   ", "password123", Role.SURVEYOR);

        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> employeeService.addEmployee(request)));
    }

    @Test
    @DisplayName("EMP_S15 Boundary: keeping your own username when editing is not a conflict")
    void updateEmployee_sameUserName_isNotAConflict() {
        Employee existing = employee(1L, Role.SURVEYOR, "anna", "password123");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findByUserName("anna")).thenReturn(Optional.of(existing));
        saveReturnsWhatItGets();

        Employee updated = employeeService.updateEmployee(1L, new EmployeeRequest("anna", "newPassword1", Role.SURVEYOR));

        assertEquals("newPassword1", updated.getPassword());
    }

    @Test
    @DisplayName("EMP_S16 Boundary: a new password with 7 characters is rejected when editing")
    void updateEmployee_sevenCharacterPassword_returnsBadRequest() {
        EmployeeRequest request = new EmployeeRequest("anna", "1234567", Role.SURVEYOR);

        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> employeeService.updateEmployee(1L, request)));
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    @DisplayName("EMP_S17 Interface: adding an employee creates the class that matches the role")
    void addEmployee_anyRole_createsMatchingClass(Role role) {
        when(employeeRepository.existsByUserName("user")).thenReturn(false);
        saveReturnsWhatItGets();

        Employee created = employeeService.addEmployee(new EmployeeRequest("user", "password123", role));

        assertEquals(role, created.getRole());
    }

    @Test
    @DisplayName("EMP_S18 Interface: changing the role replaces the employee with a new class")
    void updateEmployee_roleChanged_replacesEmployee() {
        Employee existing = employee(1L, Role.SURVEYOR, "anna", "password123");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findByUserName("anna")).thenReturn(Optional.of(existing));
        saveReturnsWhatItGets();

        Employee updated = employeeService.updateEmployee(1L, new EmployeeRequest("anna", "", Role.WORKSHOP));

        assertInstanceOf(Workshop.class, updated);
        assertEquals("password123", updated.getPassword());
        verify(employeeRepository).delete(existing);
    }

    @Test
    @DisplayName("EMP_S19 Interface: keeping the role updates the same object")
    void updateEmployee_sameRole_updatesSameObject() {
        Employee existing = employee(1L, Role.SURVEYOR, "anna", "password123");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findByUserName("anna.p")).thenReturn(Optional.empty());
        saveReturnsWhatItGets();

        Employee updated = employeeService.updateEmployee(1L, new EmployeeRequest("anna.p", "", Role.SURVEYOR));

        assertSame(existing, updated);
        assertEquals("anna.p", updated.getUserName());
        verify(employeeRepository, never()).delete(any(Employee.class));
    }

    @Test
    @DisplayName("EMP_S20 Exceptions: a username that is already taken gives 409")
    void addEmployee_takenUserName_returnsConflict() {
        when(employeeRepository.existsByUserName("anna")).thenReturn(true);
        EmployeeRequest request = new EmployeeRequest("anna", "password123", Role.SURVEYOR);

        assertEquals(HttpStatus.CONFLICT, statusOf(() -> employeeService.addEmployee(request)));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    @DisplayName("EMP_S21 Exceptions: renaming to another employee's username gives 409")
    void updateEmployee_userNameTakenByOther_returnsConflict() {
        Employee anna = employee(1L, Role.SURVEYOR, "anna", "password123");
        Employee bob = employee(2L, Role.WORKSHOP, "bob", "password123");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(anna));
        when(employeeRepository.findByUserName("bob")).thenReturn(Optional.of(bob));
        EmployeeRequest request = new EmployeeRequest("bob", "", Role.SURVEYOR);

        assertEquals(HttpStatus.CONFLICT, statusOf(() -> employeeService.updateEmployee(1L, request)));
    }

    @Test
    @DisplayName("EMP_S22 Exceptions: no role gives 400")
    void addEmployee_noRole_returnsBadRequest() {
        EmployeeRequest request = new EmployeeRequest("anna", "password123", null);

        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> employeeService.addEmployee(request)));
    }

    @Test
    @DisplayName("EMP_S23 Exceptions: an unknown id gives 404")
    void getEmployeeById_unknownId_returnsNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> employeeService.getEmployeeById(99L)));
    }

    @Test
    @DisplayName("EMP_S24 Exceptions: editing an unknown employee gives 404")
    void updateEmployee_unknownId_returnsNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());
        EmployeeRequest request = new EmployeeRequest("anna", "", Role.SURVEYOR);

        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> employeeService.updateEmployee(99L, request)));
    }

    @Test
    @DisplayName("EMP_S25 Exceptions: deleting an unknown employee gives 404")
    void deleteEmployee_unknownId_returnsNotFound() {
        when(employeeRepository.existsById(99L)).thenReturn(false);

        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> employeeService.deleteEmployee(99L)));
        verify(employeeRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("EMP_S26 Exceptions: login with an unknown username gives 401")
    void login_unknownUser_returnsUnauthorized() {
        when(employeeRepository.findByUserName("ghost")).thenReturn(Optional.empty());

        assertEquals(HttpStatus.UNAUTHORIZED, statusOf(() -> employeeService.login(new LoginRequest("ghost", "password123"))));
    }

    @Test
    @DisplayName("EMP_S27 Exceptions: login with a wrong password gives 401")
    void login_wrongPassword_returnsUnauthorized() {
        Employee anna = employee(1L, Role.SURVEYOR, "anna", "password123");
        when(employeeRepository.findByUserName("anna")).thenReturn(Optional.of(anna));

        assertEquals(HttpStatus.UNAUTHORIZED, statusOf(() -> employeeService.login(new LoginRequest("anna", "wrongPassword"))));
    }
}
