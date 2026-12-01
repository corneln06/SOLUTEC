package dk.via.solutec.Controller;

import dk.via.solutec.DTOs.Location.LoginRequest;
import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.Service.Employee.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Log in. Accounts are created by an admin.")
public class AuthController {

  private final EmployeeService employeeService;

  @Operation(summary = "Log in with username and password")
  @PostMapping("/login")
  public Employee login(@RequestBody LoginRequest request) {
    return employeeService.login(request);
  }
}