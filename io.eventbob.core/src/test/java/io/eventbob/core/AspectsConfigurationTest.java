package io.eventbob.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.eventbob.core.AspectsConfiguration.Aspect;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.api.Test;

class AspectsConfigurationTest {

  @Test
  void firstWholeNameMatchSelectsAspect() {
    AspectsConfiguration configuration = new AspectsConfiguration(List.of(
        new Aspect("other", List.of("x")),
        new Aspect("ec.*", List.of("a", "b")),
        new Aspect("echo", List.of("c"))));

    assertThat(configuration.interceptorNamesFor("echo")).contains(List.of("a", "b"));
  }

  @Test
  void patternMatchesWholeNameOnly() {
    AspectsConfiguration configuration = new AspectsConfiguration(List.of(
        new Aspect("ech", List.of("a")),
        new Aspect("echo2", List.of("b")),
        new Aspect("echo", List.of("c"))));

    assertThat(configuration.interceptorNamesFor("echo")).contains(List.of("c"));
  }

  @Test
  void patternIsCaseSensitive() {
    AspectsConfiguration configuration = new AspectsConfiguration(List.of(
        new Aspect("Echo", List.of("a"))));

    assertThat(configuration.interceptorNamesFor("echo")).isEmpty();
  }

  @Test
  void noMatchingAspectSelectsNone() {
    AspectsConfiguration configuration = new AspectsConfiguration(List.of(
        new Aspect("upper", List.of("a"))));

    assertThat(configuration.interceptorNamesFor("echo")).isEmpty();
  }

  @Test
  void emptyConfigurationSelectsNone() {
    assertThat(AspectsConfiguration.empty().interceptorNamesFor("echo")).isEmpty();
  }

  @Test
  void emptyInterceptorListShadowsLaterAspects() {
    AspectsConfiguration configuration = new AspectsConfiguration(List.of(
        new Aspect("echo", List.of()),
        new Aspect(".*", List.of("a"))));

    assertThat(configuration.interceptorNamesFor("echo")).contains(List.of());
    assertThat(configuration.interceptorNamesFor("upper")).contains(List.of("a"));
  }

  @Test
  void rejectsInvalidPattern() {
    List<Aspect> aspects = List.of(
        new Aspect("echo", List.of("a")),
        new Aspect("ec(ho", List.of("a")));

    assertThatThrownBy(() -> new AspectsConfiguration(aspects))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid capability-name pattern in aspect 2: ec(ho")
        .hasCauseInstanceOf(PatternSyntaxException.class);
  }

  @Test
  void rejectsBlankPattern() {
    List<Aspect> blank = List.of(new Aspect(" ", List.of("a")));
    List<Aspect> missing = List.of(new Aspect(null, List.of("a")));

    assertThatThrownBy(() -> new AspectsConfiguration(blank))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid capability-name pattern in aspect 1:  ");
    assertThatThrownBy(() -> new AspectsConfiguration(missing))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid capability-name pattern in aspect 1: null");
  }

  @Test
  void reportsFirstOfTwoFaultyAspects() {
    List<Aspect> aspects = List.of(
        new Aspect("echo", List.of("a")),
        new Aspect("ec(ho", List.of("a")),
        new Aspect("upper", List.of("b", "b")));

    assertThatThrownBy(() -> new AspectsConfiguration(aspects))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid capability-name pattern in aspect 2: ec(ho");
  }

  @Test
  void rejectsNameListedTwiceInOneAspect() {
    List<Aspect> aspects = List.of(new Aspect("echo", List.of("a", "b", "a")));

    assertThatThrownBy(() -> new AspectsConfiguration(aspects))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Aspect 1 lists interceptor name twice: a");
  }

  @Test
  void allowsSameNameInTwoAspects() {
    AspectsConfiguration configuration = new AspectsConfiguration(List.of(
        new Aspect("echo", List.of("a")),
        new Aspect("upper", List.of("a"))));

    assertThat(configuration.interceptorNamesFor("echo")).contains(List.of("a"));
    assertThat(configuration.interceptorNamesFor("upper")).contains(List.of("a"));
  }

  @Test
  void rejectsBlankInterceptorName() {
    List<Aspect> blank = List.of(
        new Aspect("echo", List.of("a")),
        new Aspect("upper", List.of("a", " ")));
    List<Aspect> missing = List.of(new Aspect("echo", Arrays.asList("a", null)));

    assertThatThrownBy(() -> new AspectsConfiguration(blank))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Aspect 2 lists a blank interceptor name");
    assertThatThrownBy(() -> new AspectsConfiguration(missing))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Aspect 1 lists a blank interceptor name");
  }

  @Test
  void rejectsNullInterceptorNameList() {
    List<Aspect> aspects = List.of(new Aspect("echo", null));

    assertThatThrownBy(() -> new AspectsConfiguration(aspects))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Aspect 1 has no interceptor-name list");
  }

  @Test
  void rejectsNullAspect() {
    List<Aspect> aspects = Arrays.asList(new Aspect("echo", List.of("a")), null);

    assertThatThrownBy(() -> new AspectsConfiguration(aspects))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Aspect 2 is null");
  }

  @Test
  void rejectsNullAspectList() {
    assertThatThrownBy(() -> new AspectsConfiguration(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("aspects");
  }

  @Test
  void isUnaffectedByLaterChangesToSuppliedLists() {
    List<String> names = new ArrayList<>(List.of("a"));
    List<Aspect> aspects = new ArrayList<>(List.of(new Aspect("echo", names)));
    AspectsConfiguration configuration = new AspectsConfiguration(aspects);

    names.add("b");
    aspects.clear();

    assertThat(configuration.interceptorNamesFor("echo")).contains(List.of("a"));
  }
}
