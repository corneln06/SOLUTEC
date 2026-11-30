package dk.via.solutec.Model.Employee;

import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@DiscriminatorValue("WORKSHOP")
@NoArgsConstructor
public class Workshop extends Employee {

  public Workshop(String userName, String password) {
    super(userName, password);
  }

  @Override
  public Role getRole() {
    return Role.WORKSHOP;
  }

  @Override
  public List<StageStatus> getResponsibleFor() {
    return List.of(StageStatus.BUILDING); // TODO: confirm with the group
  }
}