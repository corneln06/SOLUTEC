package dk.via.solutec.Messaging;

import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.ProjectStep;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Model.Role;
import dk.via.solutec.Repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;


@Component
public class EventPublisher {

  private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);

  private final RabbitTemplate rabbitTemplate;
  private final EmployeeRepository employeeRepository;

  public EventPublisher(RabbitTemplate rabbitTemplate, EmployeeRepository employeeRepository) {
    this.rabbitTemplate = rabbitTemplate;
    this.employeeRepository = employeeRepository;
  }

  public void stepCompleted(Project project, Long stepId, Long employeeId) {
    try {
      String who = employeeRepository.findById(employeeId)
          .map(Employee::getUserName)
          .orElse("Someone");

      String stepTitle = project.getItems().stream()
          .flatMap(item -> item.getSteps().stream())
          .filter(step -> step.getId().equals(stepId))
          .map(ProjectStep::getTitle)
          .findFirst()
          .orElse("A step");

      send(RabbitConfiguration.PROJECT_UPDATED_KEY, new ProjectUpdatedEvent(id(), project.getId(), project.getName(),
          stepTitle + " was completed by " + who, employeeId));
    } catch (Exception e) {
      log.warn("Could not publish step completed for project {}: {}", project.getId(), e.getMessage());
    }
  }

  public void stageMoved(Project project, Long employeeId) {
    try {
      send(RabbitConfiguration.PROJECT_UPDATED_KEY, new ProjectUpdatedEvent(id(), project.getId(), project.getName(),
          "Moved to stage " + stageName(project.getStage()), employeeId));

      List<String> roles = project.getItems().stream()
          .flatMap(item -> item.getSteps().stream())
          .filter(step -> step.getStage() == project.getStage())
          .map(ProjectStep::getRoleAssigned)
          .filter(role -> role != null && role != Role.ADMIN)
          .distinct()
          .map(Enum::name)
          .toList();

      if (!roles.isEmpty()) {
        send(RabbitConfiguration.PROJECT_STAGE_CHANGED_KEY, new ProjectStageChangedEvent(id(), project.getId(),
            project.getName(), project.getStage().name(), toLocalDate(project.getProjectDeadline()),
            roles, employeeId));
      }
    } catch (Exception e) {
      log.warn("Could not publish stage change for project {}: {}", project.getId(), e.getMessage());
    }
  }

  private void send(String routingKey, Object event) {
    rabbitTemplate.convertAndSend(RabbitConfiguration.EXCHANGE, routingKey, event);
  }

  private static String id() {
    return UUID.randomUUID().toString();
  }

  private static LocalDate toLocalDate(Date date) {
    if (date == null) return null;
    if (date instanceof java.sql.Date sqlDate) return sqlDate.toLocalDate();
    return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
  }
  public static String stageName(StageStatus stage) {
    return switch (stage) {
      case PLANNING_AND_BUDGET -> "Planning & budget";
      case BUILDING -> "Building";
      case INSTALL -> "Install";
      case CLOSURE -> "Closure";
      case AFTERSERVICE -> "Afterservice";
    };
  }
}