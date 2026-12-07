package io.eventbob.acceptance;

import io.eventbob.acceptance.support.Images;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Dropwizard realization of {@link InterceptCapabilityAcceptanceTest}.
 */
@Testcontainers
class DropwizardInterceptCapabilityAcceptanceTest extends InterceptCapabilityAcceptanceTest {

  @Override
  protected ImageFromDockerfile brokenImage() {
    return Images.dwEchoBroken();
  }

  @Override
  protected int port() {
    return Images.DW_ECHO_PORT;
  }
}
