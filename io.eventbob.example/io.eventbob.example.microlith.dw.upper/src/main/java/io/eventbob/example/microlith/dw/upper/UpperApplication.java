package io.eventbob.example.microlith.dw.upper;

import io.dropwizard.core.Application;
import io.dropwizard.core.Configuration;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;
import io.eventbob.dropwizard.EventBobBundle;
import java.nio.file.Path;
import java.util.List;

/**
 * Upper Dropwizard microlith application.
 *
 * <p>This Dropwizard microlith hosts the upper capability from the capabilities JAR
 * {@code /capabilities/upper.jar}. It is a single-capability deployment.
 */
public class UpperApplication extends Application<Configuration> {

  private final EventBobBundle bundle = new EventBobBundle(
      List.of(Path.of("/capabilities/upper.jar")),
      null
  );

  /**
   * Main method.
   *
   * @param args The command line arguments.
   * @throws Exception Thrown if the application fails to start.
   */
  public static void main(String[] args) throws Exception {
    new UpperApplication().run(args);
  }

  @Override
  public void initialize(Bootstrap<Configuration> bootstrap) {
    bootstrap.addBundle(bundle);
  }

  @Override
  public void run(Configuration configuration, Environment environment) {
    // All wiring is handled by EventBobBundle.run()
  }
}
