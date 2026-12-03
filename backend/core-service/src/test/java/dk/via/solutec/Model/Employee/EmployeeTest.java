package dk.via.solutec.Model.Employee;

import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeTest {

    @Test
    @DisplayName("EMP_M01 Zero: a new employee has no id before it is saved")
    void newEmployee_hasNoId() {
        Employee employee = new Surveyor("anna", "password123");

        assertNull(employee.getId());
    }

    @Test
    @DisplayName("EMP_M02 One: the factory creates an Admin for the ADMIN role")
    void factory_adminRole_createsAdmin() {
        Employee employee = EmployeeFactory.create(Role.ADMIN, "boss", "password123");

        assertInstanceOf(Admin.class, employee);
    }

    @Test
    @DisplayName("EMP_M03 One: the factory creates a Surveyor for the SURVEYOR role")
    void factory_surveyorRole_createsSurveyor() {
        Employee employee = EmployeeFactory.create(Role.SURVEYOR, "anna", "password123");

        assertInstanceOf(Surveyor.class, employee);
    }

    @Test
    @DisplayName("EMP_M04 One: the factory creates a Workshop for the WORKSHOP role")
    void factory_workshopRole_createsWorkshop() {
        Employee employee = EmployeeFactory.create(Role.WORKSHOP, "bob", "password123");

        assertInstanceOf(Workshop.class, employee);
    }

    @Test
    @DisplayName("EMP_M05 Many: an admin is responsible for every stage")
    void admin_isResponsibleForAllStages() {
        Employee admin = new Admin("boss", "password123");

        assertEquals(List.of(StageStatus.values()), admin.getResponsibleFor());
    }

    @Test
    @DisplayName("EMP_M06 Many: a surveyor is responsible for planning & budget and install")
    void surveyor_isResponsibleForPlanningAndInstall() {
        Employee surveyor = new Surveyor("anna", "password123");

        assertEquals(List.of(StageStatus.PLANNING_AND_BUDGET, StageStatus.INSTALL), surveyor.getResponsibleFor());
    }

    @Test
    @DisplayName("EMP_M07 Boundary: a workshop employee is only responsible for building")
    void workshop_isOnlyResponsibleForBuilding() {
        Employee workshop = new Workshop("bob", "password123");

        assertEquals(List.of(StageStatus.BUILDING), workshop.getResponsibleFor());
        assertFalse(workshop.getResponsibleFor().contains(StageStatus.CLOSURE));
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    @DisplayName("EMP_M08 Interface: the factory gives every role the right class, username and password")
    void factory_anyRole_keepsRoleUserNameAndPassword(Role role) {
        Employee employee = EmployeeFactory.create(role, "user", "password123");

        assertEquals(role, employee.getRole());
        assertEquals("user", employee.getUserName());
        assertEquals("password123", employee.getPassword());
    }

    @Test
    @DisplayName("EMP_M09 Interface: polymorphism - the same method gives a different role per subclass")
    void employees_polymorphism_eachClassReturnsOwnRole() {
        List<Employee> employees = List.of(
                new Admin("boss", "password123"),
                new Surveyor("anna", "password123"),
                new Workshop("bob", "password123"));

        List<Role> roles = employees.stream().map(Employee::getRole).toList();

        assertEquals(List.of(Role.ADMIN, Role.SURVEYOR, Role.WORKSHOP), roles);
    }

    @Test
    @DisplayName("EMP_M10 Exceptions: the factory throws when no role is given")
    void factory_nullRole_throws() {
        assertThrows(NullPointerException.class,
                () -> EmployeeFactory.create(null, "anna", "password123"));
    }
}
