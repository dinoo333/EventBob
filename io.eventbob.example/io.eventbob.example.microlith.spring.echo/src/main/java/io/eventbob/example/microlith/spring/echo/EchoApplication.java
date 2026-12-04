package io.eventbob.example.microlith.spring.echo;

import io.eventbob.spring.EventBobConfig;
import io.eventbob.spring.adapter.RemoteCapability;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * Echo microlith application.
 *
 * <p>This Spring Boot microlith hosts the echo, invert and lower capabilities from the
 * capabilities JARs {@code /capabilities/echo.jar} and {@code /capabilities/lower.jar}, and
 * delegates upper to a remote microlith. It co-locates several capabilities in one deployable
 * unit.
 * </p>
 */
@SpringBootApplication
@ComponentScan(basePackages = {"io.eventbob.spring", "io.eventbob.example.microlith.spring.echo"})
@Import(EventBobConfig.class)
public class EchoApplication {

  /**
   * Main method to start the application.
   *
   * @param args App args.
   */
  public static void main(String[] args) {
    SpringApplication.run(EchoApplication.class, args);
  }

  /**
   * Define the capabilities JARs to load.
   *
   * @return Paths to the capabilities JARs.
   */
  @Bean
  public List<Path> handlerJarPaths() {
    return List.of(Path.of("/capabilities/echo.jar"), Path.of("/capabilities/lower.jar"));
  }

  /**
   * Define remote capabilities.
   *
   * @return List of remote capabilities.
   */
  @Bean
  public List<RemoteCapability> remoteCapabilities() {
    return List.of(
        new RemoteCapability("upper", URI.create("http://localhost:8081"))
    );
  }
}
