package dk.via.solutec.Grpc;

import com.solutec.core.grpc.ProjectServiceGrpc;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class GrpcClientConfig {

  @Bean
  public ProjectServiceGrpc.ProjectServiceBlockingStub projectServiceStub(
      GrpcChannelFactory channels,
      @Value("${core.grpc.address:localhost:9090}") String coreAddress) {
    return ProjectServiceGrpc.newBlockingStub(channels.createChannel(coreAddress));
  }
}