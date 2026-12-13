package dk.via.solutec.Messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitConfiguration
{
  public static final String EXCHANGE = "solutec.events";
  public static final String PROJECT_UPDATED_KEY = "project.updated";
  public static final String PROJECT_STAGE_CHANGED_KEY = "project.stage.changed";


  @Bean
  public TopicExchange eventsExchange(){
    return new TopicExchange(EXCHANGE, true,false);
  }
  @Bean public MessageConverter jsonMessageConverter(){
    return new JacksonJsonMessageConverter();
  }
}
