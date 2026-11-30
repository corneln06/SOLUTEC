package dk.via.solutec.Service;

import dk.via.solutec.Dto.EmployeeRequest;
import dk.via.solutec.Dto.LoginRequest;
import dk.via.solutec.Model.Employee.Employee;

import java.util.List;

public interface EmployeeService {
  List<Employee> getAllEmployees();

  Employee getEmployeeById(Long id);

  Employee createEmployee(EmployeeRequest request);

  Employee updateEmployee(Long id, EmployeeRequest request);

  void deleteEmployee(Long id);

  Employee login(LoginRequest request);
}