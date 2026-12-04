package io.eventbob.acceptance.broken.spring;

import io.eventbob.acceptance.broken.common.BrokenMode;
import io.eventbob.spring.EventBobConfig;
import java.nio.file.Path;
import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * Spring Boot application that hosts the capabilities JARs selected by the {@code BROKEN_MODE}
 * environment variable (see {@link BrokenMode}).
 *
 * <p>Used by {@code BootstrapMicrolithAcceptanceTest} to prove that startup aborts, and by
 * {@code ShutDownMicrolithAcceptanceTest} to prove that in-flight work completes on shutdown.
 * It hosts capabilities JARs through {@link EventBobConfig} exactly as {@code EchoApplication}
 * does.
 * </p>
 */
@SpringBootApplication
@ComponentScan(basePackages = {"io.eventbob.spring", "io.eventbob.acceptance.broken.spring"})
@Import(EventBobConfig.class)
public class BrokenEchoApplication {

  /**
   * Main method to start the application.
   *
   * @param args App args.
   */
  public static void main(String[] args) {
    SpringApplication.run(BrokenEchoApplication.class, args);
  }

  /**
   * Define the capabilities JARs to load.
   *
   * @return the capabilities JAR paths for this process' {@code BROKEN_MODE}
   */
  @Bean
  public List<Path> handlerJarPaths() {
    return BrokenMode.capabilitiesJars();
  }
}
