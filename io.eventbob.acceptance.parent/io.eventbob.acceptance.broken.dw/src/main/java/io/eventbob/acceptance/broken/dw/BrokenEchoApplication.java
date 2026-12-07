package io.eventbob.acceptance.broken.dw;

import io.dropwizard.core.Application;
import io.dropwizard.core.Configuration;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;
import io.eventbob.acceptance.broken.common.BrokenMode;
import io.eventbob.dropwizard.EventBobBundle;

/**
 * Dropwizard application that hosts the capabilities JARs selected by the {@code BROKEN_MODE}
 * environment variable, with the aspects configuration at the location the
 * {@code EVENTBOB_ASPECTS_LOCATION} environment variable supplies, if any (see
 * {@link BrokenMode}).
 *
 * <p>Used by {@code BootstrapMicrolithAcceptanceTest} to prove that startup aborts, and by
 * {@code ShutDownMicrolithAcceptanceTest} to prove that in-flight work completes on shutdown.
 * It hosts capabilities JARs through {@link EventBobBundle} exactly as {@code EchoApplication}
 * does.
 * </p>
 */
public class BrokenEchoApplication extends Application<Configuration> {

  private final EventBobBundle bundle = new EventBobBundle(
      BrokenMode.capabilitiesJars(), null, BrokenMode.aspectsLocation());

  /**
   * Main method.
   *
   * @param args Arguments.
   * @throws Exception If startup fails.
   */
  public static void main(String[] args) throws Exception {
    new BrokenEchoApplication().run(args);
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
