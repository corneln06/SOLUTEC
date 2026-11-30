package dk.via.solutec.Model.Employee;

import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@DiscriminatorValue("ADMIN")
@NoArgsConstructor
public class Admin extends Employee {

  public Admin(String userName, String password) {
    super(userName, password);
  }

  @Override
  public Role getRole() {
    return Role.ADMIN;
  }

  @Override
  public List<StageStatus> getResponsibleFor() {
    return List.of(StageStatus.values()); // admin can see and manage every stage
  }
}