package io.eventbob.acceptance;

import io.eventbob.acceptance.support.Images;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Dropwizard realization of {@link BootstrapMicrolithAcceptanceTest}.
 */
@Testcontainers
class DropwizardBootstrapMicrolithAcceptanceTest extends BootstrapMicrolithAcceptanceTest {

  @Override
  protected ImageFromDockerfile goodImage() {
    return Images.dwEcho();
  }

  @Override
  protected ImageFromDockerfile brokenImage() {
    return Images.dwEchoBroken();
  }

  /** Jetty's server-started log line (Jetty 12 abbreviates org.eclipse.jetty.server as oejs). */
  @Override
  protected String serverStartedMarker() {
    return "Started oejs.Server@";
  }

  @Override
  protected int port() {
    return Images.DW_ECHO_PORT;
  }
}
