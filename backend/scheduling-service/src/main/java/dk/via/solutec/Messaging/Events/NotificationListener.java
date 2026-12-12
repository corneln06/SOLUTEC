package dk.via.solutec.Messaging.Events;

import dk.via.solutec.Messaging.RabbitConfiguration;
import dk.via.solutec.Model.Notification;
import dk.via.solutec.Repository.NotificationRepository;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationListener
{
  private final NotificationRepository notificationRepository;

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
}
