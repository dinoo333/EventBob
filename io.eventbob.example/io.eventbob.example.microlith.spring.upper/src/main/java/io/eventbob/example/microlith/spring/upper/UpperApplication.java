package io.eventbob.example.microlith.spring.upper;

import io.eventbob.spring.EventBobConfig;
import java.nio.file.Path;
import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * Upper microlith application.
 *
 * <p>This Spring Boot microlith hosts the upper capability from the capabilities JAR
 * {@code /capabilities/upper.jar}. It is a single-capability deployment.
 */
@SpringBootApplication
@ComponentScan(basePackages = {"io.eventbob.spring", "io.eventbob.example.microlith.spring.upper"})
@Import(EventBobConfig.class)
public class UpperApplication {

  /**
   * Main method to start the application.
   *
   * @param args App args.
   */
  public static void main(String[] args) {
    SpringApplication.run(UpperApplication.class, args);
  }

  /**
   * Define the capabilities JARs to load.
   *
   * @return Paths to the capabilities JARs.
   */
  @Bean
  public List<Path> handlerJarPaths() {
    return List.of(Path.of("/capabilities/upper.jar"));
  }
}
