package dk.via.solutec.Config;

import dk.via.solutec.Model.Employee.Admin;
import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.Repository.EmployeeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminSeederTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Test
    @DisplayName("SEED_01 Zero: with no employees, a first admin is created")
    void run_noEmployees_createsAdmin() {
        when(employeeRepository.count()).thenReturn(0L);
        ArgumentCaptor<Employee> saved = ArgumentCaptor.forClass(Employee.class);

        new AdminSeeder(employeeRepository).run();

        verify(employeeRepository).save(saved.capture());
        assertInstanceOf(Admin.class, saved.getValue());
        assertEquals("admin", saved.getValue().getUserName());
    }

    @Test
    @DisplayName("SEED_02 One: with one employee already there, nothing is created")
    void run_oneEmployee_createsNothing() {
        when(employeeRepository.count()).thenReturn(1L);

        new AdminSeeder(employeeRepository).run();

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    @DisplayName("SEED_03 Many: with many employees, nothing is created")
    void run_manyEmployees_createsNothing() {
        when(employeeRepository.count()).thenReturn(25L);

        new AdminSeeder(employeeRepository).run();

        verify(employeeRepository, never()).save(any(Employee.class));
    }
}
