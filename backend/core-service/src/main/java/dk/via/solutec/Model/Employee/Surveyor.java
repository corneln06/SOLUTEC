package dk.via.solutec.Model.Employee;

import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@DiscriminatorValue("SURVEYOR")
@NoArgsConstructor
public class Surveyor extends Employee {

  public Surveyor(String userName, String password) {
    super(userName, password);
  }

  @Override
  public Role getRole() {
    return Role.SURVEYOR;
  }

  @Override
  public List<StageStatus> getResponsibleFor() {
    return List.of(StageStatus.PLANNING_AND_BUDGET, StageStatus.INSTALL); // TODO: confirm with the group
  }
}