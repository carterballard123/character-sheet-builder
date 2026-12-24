package com.carterballard.charactersheetbuilder.error;

import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Endpoints that fail on purpose. Only exists in src/test, so it is never packaged. Component
// scanning finds it during tests, so every test class still shares one running app.
@RestController
@RequestMapping("/test/errors")
class ErrorTestController {

	static final String SECRET = "made-up-secret-7f3a";

	record Hero(
			// "can" sorts before "is", so only the "is required first" rule picks the right one.
			@NotBlank(message = "Name is required") @Size(min = 2, max = 50,
					message = "Name can be 2 to 50 characters") String name,
			@Min(value = 1, message = "Level must be at least 1") @Max(value = 20,
					message = "Level must be at most 20") int level,
			// No message of its own, to test the built-in one.
			@NotBlank String species) {
	}

	@PostMapping("/body")
	void body(@Valid @RequestBody Hero hero) {
	}

	@GetMapping("/query-object")
	void queryObject(@Valid Hero hero) {
	}

	@GetMapping("/query-param")
	void queryParam(@RequestParam @Min(value = 1, message = "Page must be at least 1") int page) {
	}

	@GetMapping("/service")
	void service() {
		throw new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "This hero cannot level up.",
				Map.of("level", "Level is already 20"));
	}

	@GetMapping("/crash")
	void crash() {
		throw new IllegalStateException(SECRET);
	}

}
