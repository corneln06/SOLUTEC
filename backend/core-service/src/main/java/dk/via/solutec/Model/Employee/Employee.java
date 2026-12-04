package dk.via.solutec.Model.Employee;

import com.fasterxml.jackson.annotation.JsonProperty;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "employees")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
public abstract class Employee {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private String userName;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @Column(nullable = false)
  private String password;

  protected Employee(String userName, String password) {
    this.userName = userName;
    this.password = password;
  }

  public abstract Role getRole();

  public abstract List<StageStatus> getResponsibleFor();
}