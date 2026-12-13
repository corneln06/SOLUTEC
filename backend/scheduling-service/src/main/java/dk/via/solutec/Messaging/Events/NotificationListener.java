package dk.via.solutec.Messaging.Events;

import dk.via.solutec.Messaging.RabbitConfiguration;
import dk.via.solutec.Model.Notification;
import dk.via.solutec.Repository.NotificationRepository;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Repository;

import java.time.format.DateTimeFormatter;

@Repository
public class NotificationListener
{
  private final NotificationRepository notificationRepository;
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");

  public NotificationListener(NotificationRepository notificationRepository)
  {
    this.notificationRepository = notificationRepository;
  }
  @RabbitListener(queues = RabbitConfiguration.PROJECT_UPDATED_QUEUE)
  @Transactional
  public void onProjectUpdated(ProjectUpdatedEvent event){
    if(notificationRepository.existsByEventId(event.eventId())){
      return;
    }
    Notification notification = new Notification();
    notification.setEventId(event.eventId());
    notification.setTargetRole("ADMIN");
    notification.setProjectId(event.projectId());
    notification.setMessage("%s: %s".formatted(event.projectName(), event.change()));
    notification.setActorId(event.actorId());

    notificationRepository.save(notification);

  }
  @RabbitListener(queues = RabbitConfiguration.PROJECT_STAGE_CHANGED_QUEUE)
  @Transactional
  public void onProjectStageChanged(ProjectStageChangedEvent event) {
    String message = "New task: %s moved to %s.%s".formatted(
        event.projectName(),
        stageLabel(event.stage()),
        event.deadline() == null ? "" : " Deadline " + event.deadline().format(DATE) + ".");

    for (String role : event.roles()) {
      String eventId = event.eventId() + ":" + role;
      if (notificationRepository.existsByEventId(eventId)) {
        continue;
      }

      Notification notification = new Notification();
      notification.setEventId(eventId);
      notification.setTargetRole(role.toUpperCase());
      notification.setProjectId(event.projectId());
      notification.setActorId(event.actorId());
      notification.setMessage(message);
      notificationRepository.save(notification);
    }
  }
  private static String stageLabel(String stage) {
    return switch (stage) {
      case "PLANNING_AND_BUDGET" -> "Planning & budget";
      case "BUILDING" -> "Building";
      case "INSTALL" -> "Install";
      case "CLOSURE" -> "Closure";
      case "AFTERSERVICE" -> "After service";
      default -> stage;
    };

}
}
