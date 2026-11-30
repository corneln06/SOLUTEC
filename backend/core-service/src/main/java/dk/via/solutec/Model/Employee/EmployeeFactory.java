package dk.via.solutec.Model.Employee;

import dk.via.solutec.Model.Role;

// Factory pattern: creates the right Employee subclass for a role
public class EmployeeFactory {

  private EmployeeFactory() {
  }

  public static Employee create(Role role, String userName, String password) {
    return switch (role) {
      case ADMIN -> new Admin(userName, password);
      case WORKSHOP -> new Workshop(userName, password);
      case SURVEYOR -> new Surveyor(userName, password);
    };
  }
}