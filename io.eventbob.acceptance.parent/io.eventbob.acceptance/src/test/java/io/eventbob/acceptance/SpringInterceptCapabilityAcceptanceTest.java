package io.eventbob.acceptance;

import io.eventbob.acceptance.support.Images;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Spring realization of {@link InterceptCapabilityAcceptanceTest}.
 */
@Testcontainers
class SpringInterceptCapabilityAcceptanceTest extends InterceptCapabilityAcceptanceTest {

  @Override
  protected ImageFromDockerfile brokenImage() {
    return Images.springEchoBroken();
  }

  @Override
  protected int port() {
    return Images.SPRING_ECHO_PORT;
  }
}
