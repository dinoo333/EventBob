package io.eventbob.example.microlith.dw.echo;

import io.dropwizard.core.Application;
import io.dropwizard.core.Configuration;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;
import io.eventbob.dropwizard.EventBobBundle;
import io.eventbob.dropwizard.adapter.RemoteCapability;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;

/**
 * Echo Dropwizard microlith application.
 *
 * <p>This Dropwizard microlith hosts the echo, invert and lower capabilities from the
 * capabilities JARs {@code /capabilities/echo.jar} and {@code /capabilities/lower.jar}, and
 * delegates upper to a remote microlith. It co-locates several capabilities in one deployable
 * unit.
 * </p>
 */
public class EchoApplication extends Application<Configuration> {

  private final EventBobBundle bundle = new EventBobBundle(
      List.of(Path.of("/capabilities/echo.jar"), Path.of("/capabilities/lower.jar")),
      List.of(new RemoteCapability("upper", URI.create("http://localhost:8082")))
  );

  /**
   * Main method.
   *
   * @param args Arguments.
   * @throws Exception If anything goes wrong.
   */
  public static void main(String[] args) throws Exception {
    new EchoApplication().run(args);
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
