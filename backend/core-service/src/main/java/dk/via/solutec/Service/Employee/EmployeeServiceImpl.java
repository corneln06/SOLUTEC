package dk.via.solutec.Service.Employee;

import dk.via.solutec.DTOs.Location.EmployeeRequest;
import dk.via.solutec.DTOs.Location.LoginRequest;
import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.Model.Employee.EmployeeFactory;
import dk.via.solutec.Repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

  private final EmployeeRepository employeeRepository;

  @Override
  public List<Employee> getAllEmployees() {
    return employeeRepository.findAll();
  }

  @Override
  public Employee getEmployeeById(Long id) {
    return employeeRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
  }

  @Override
  public Employee addEmployee(EmployeeRequest request) {
    validate(request, true);
    if (employeeRepository.existsByUserName(request.userName())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "This username is already taken");
    }
    Employee employee = EmployeeFactory.create(request.role(), request.userName(), request.password());
    return employeeRepository.save(employee);
  }

  @Override
  @Transactional
  public Employee updateEmployee(Long id, EmployeeRequest request) {
    validate(request, false);
    Employee existing = getEmployeeById(id);

    employeeRepository.findByUserName(request.userName())
        .filter(other -> !other.getId().equals(id))
        .ifPresent(other -> {
          throw new ResponseStatusException(HttpStatus.CONFLICT, "This username is already taken");
        });

    // Empty password = keep the old one
    String password = isBlank(request.password()) ? existing.getPassword() : request.password();

    // The role decides the class, so a role change means replacing the employee with a new object
    if (existing.getRole() != request.role()) {
      employeeRepository.delete(existing);
      employeeRepository.flush();
      return employeeRepository.save(EmployeeFactory.create(request.role(), request.userName(), password));
    }

    existing.setUserName(request.userName());
    existing.setPassword(password);
    return employeeRepository.save(existing);
  }

  @Override
  public void deleteEmployee(Long id) {
    if (!employeeRepository.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
    }
    employeeRepository.deleteById(id);
  }

  @Override
  public Employee login(LoginRequest request) {
    Employee employee = employeeRepository.findByUserName(request.userName())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password"));
    if (!employee.getPassword().equals(request.password())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password");
    }
    return employee;
  }

  private void validate(EmployeeRequest request, boolean passwordRequired) {
    if (isBlank(request.userName())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username is required");
    }
    if (request.role() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role is required");
    }
    boolean passwordGiven = !isBlank(request.password());
    if ((passwordRequired || passwordGiven) && (!passwordGiven || request.password().length() < 8)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at least 8 characters");
    }
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}