package dk.via.solutec.Config;

import dk.via.solutec.Model.Employee.Admin;
import dk.via.solutec.Repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Creates a first admin when there are no employees yet, so someone can log in and create the others
@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

  private final EmployeeRepository employeeRepository;

  @Override
  public void run(String... args) {
    if (employeeRepository.count() == 0) {
      employeeRepository.save(new Admin("admin", "admin123"));
    }
  }
}