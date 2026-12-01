package dk.via.solutec.Controller;

import dk.via.solutec.DTOs.Location.EmployeeRequest;
import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.Service.Employee.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Admin: create, edit and remove employee accounts")
public class EmployeeController {

  private final EmployeeService employeeService;

  @Operation(summary = "Get all employees")
  @GetMapping
  public List<Employee> getAll() {
    return employeeService.getAllEmployees();
  }

  @Operation(summary = "Get one employee")
  @GetMapping("/{id}")
  public Employee getById(@PathVariable Long id) {
    return employeeService.getEmployeeById(id);
  }

  @Operation(summary = "Create an employee account with a role")
  @PostMapping
  public ResponseEntity<Employee> create(@RequestBody EmployeeRequest request) {
    Employee created = employeeService.addEmployee(request);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}").buildAndExpand(created.getId()).toUri();
    return ResponseEntity.created(location).body(created);
  }

  @Operation(summary = "Update an employee (empty password = keep the old one)")
  @PutMapping("/{id}")
  public Employee update(@PathVariable Long id, @RequestBody EmployeeRequest request) {
    return employeeService.updateEmployee(id, request);
  }

  @Operation(summary = "Delete an employee")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    employeeService.deleteEmployee(id);
    return ResponseEntity.noContent().build();
  }
}