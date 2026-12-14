package com.docker.docker_beginner;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(DockerBeginnerApplicationTests.ValidationTestConfiguration.class)
class DockerBeginnerApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void acceptsUserIdMatchingTheExpectedPattern() throws Exception {
		mockMvc.perform(get("/users").param("userId", "IN_20261119_USR-0997"))
				.andExpect(status().isOk())
				.andExpect(content().string("IN_20261119_USR-0997"));
	}

	@Test
	void returnsCentralizedErrorForInvalidUserId() throws Exception {
		mockMvc.perform(get("/users").param("userId", "IN_20261119_USR-ABC!"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.message")
						.value("userId must contain 1-64 letters, digits, underscores, or hyphens"));
	}

	@Test
	void handlesSpringMvcMethodValidationException() throws Exception {
		mockMvc.perform(get("/test/method-validation").param("value", "invalid"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.message").value("query value is invalid"));
	}

	@Test
	void handlesInvalidRequestBodyException() throws Exception {
		mockMvc.perform(post("/test/body-validation")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"value\":\"invalid\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.message").value("body value is invalid"));
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class ValidationTestConfiguration {

		@Bean
		ValidationTestController validationTestController() {
			return new ValidationTestController();
		}
	}

	@RestController
	static class ValidationTestController {

		@GetMapping("/test/method-validation")
		String validateMethodParameter(
				@RequestParam
				@Pattern(regexp = "expected", message = "query value is invalid")
				String value) {
			return value;
		}

		@PostMapping("/test/body-validation")
		String validateRequestBody(@Valid @RequestBody ValidationRequest request) {
			return request.value();
		}
	}

	public record ValidationRequest(
			@Pattern(regexp = "expected", message = "body value is invalid") String value) {
	}

}
