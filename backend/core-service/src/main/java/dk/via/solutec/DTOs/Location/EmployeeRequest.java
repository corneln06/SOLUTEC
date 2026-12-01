package dk.via.solutec.DTOs.Location;

import dk.via.solutec.Model.Role;

public record EmployeeRequest(String userName, String password, Role role) {
}