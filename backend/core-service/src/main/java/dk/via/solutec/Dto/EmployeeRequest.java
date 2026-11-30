package dk.via.solutec.Dto;

import dk.via.solutec.Model.Role;

public record EmployeeRequest(String userName, String password, Role role) {
}