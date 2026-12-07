package io.eventbob.spring;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.eventbob.core.EventBob;
import io.eventbob.core.EventBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class EventControllerTest {
  private static final String YAML = "application/yaml";
  private static final String JSON_REQUEST =
      "{\"source\":\"test\",\"target\":\"echo\",\"payload\":\"hi\"}";

  /**
   * The YAML dependency makes Spring register a YAML message converter; the endpoint must still
   * consume and produce JSON only, as the Dropwizard host does.
   */
  @Test
  void shouldRejectYamlRequest() throws Exception {
    try (EventBob eventBob = EventBob
        .builder()
        .eventBuilder(EventBuilder.builder().build())
        .handler("echo", (event, eventBuilder, dispatcher) ->
            eventBuilder.response(event).payload(event.getPayload()).build())
        .build()) {
      MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new EventController(eventBob)).build();

      MvcResult json = mockMvc
          .perform(post("/events")
              .contentType(MediaType.APPLICATION_JSON)
              .accept(MediaType.APPLICATION_JSON)
              .content(JSON_REQUEST))
          .andExpect(request().asyncStarted())
          .andReturn();
      mockMvc
          .perform(asyncDispatch(json))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.payload").value("hi"));

      mockMvc
          .perform(post("/events")
              .contentType(YAML)
              .content("source: test\ntarget: echo\npayload: hi\n"))
          .andExpect(status().isUnsupportedMediaType());
      mockMvc
          .perform(post("/events")
              .contentType(MediaType.APPLICATION_JSON)
              .accept(YAML)
              .content(JSON_REQUEST))
          .andExpect(status().isNotAcceptable());
    }
  }
}
