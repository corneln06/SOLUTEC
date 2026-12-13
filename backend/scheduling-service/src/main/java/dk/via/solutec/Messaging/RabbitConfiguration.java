package dk.via.solutec.Messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration
{
  public static final String EXCHANGE = "solutec.events";
  public static final String PROJECT_UPDATED_KEY = "project.updated";
  public static final String PROJECT_UPDATED_QUEUE = "scheduling.project-updated";
  public static final String PROJECT_STAGE_CHANGED_KEY = "project.stage.changed";
  public static final String PROJECT_STAGE_CHANGED_QUEUE = "scheduling.project-stage-changed";


  @Bean
  public TopicExchange eventsExchange(){
    return new TopicExchange(EXCHANGE, true, false);
  }
  @Bean public Queue projectUpdatedQueue(){
    return QueueBuilder.durable(PROJECT_UPDATED_QUEUE).build();
  }
  @Bean
  public Binding projectUpdatedBinding(){
    return BindingBuilder.bind(projectUpdatedQueue()).to(eventsExchange()).with(PROJECT_UPDATED_KEY);
  }
  @Bean
  public MessageConverter jsonMessageConverter(){
    return new JacksonJsonMessageConverter();
  }
  @Bean
  public Queue projectStageChangedQueue() {
    return QueueBuilder.durable(PROJECT_STAGE_CHANGED_QUEUE).build();
  }

  @Bean
  public Binding projectStageChangedBinding() {
    return BindingBuilder.bind(projectStageChangedQueue()).to(eventsExchange()).with(PROJECT_STAGE_CHANGED_KEY);
  }
}
