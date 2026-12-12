package dk.via.solutec.Messaging;

import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class EventPublisher
{
  private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
  private final RabbitTemplate rabbitTemplate;

  public EventPublisher(RabbitTemplate rabbitTemplate)
  {
    this.rabbitTemplate = rabbitTemplate;
  }
  public void projectUpdated(long projectId, String projectName, String change, Long actorId){
      publish(RabbitConfiguration.PROJECT_UPDATED_KEY, new ProjectUpdatedEvent(
          UUID.randomUUID().toString(), projectId, projectName, change, actorId));
  }

  private void publish(String routingKey, Object event){
    try{
      rabbitTemplate.convertAndSend(RabbitConfiguration.EXCHANGE, routingKey, event);
    }
    catch (Exception e)
    {
      log.warn("Could not publish {}: {}", routingKey, e.getMessage());
    }
  }
  public void projectStageChanged(long projectId, String projectName, String stage,
      LocalDate deadline, List<String> roles, Long actorId) {
    publish(RabbitConfiguration.PROJECT_STAGE_CHANGED_KEY, new ProjectStageChangedEvent(
        UUID.randomUUID().toString(), projectId, projectName, stage, deadline, roles, actorId));
  }
}
