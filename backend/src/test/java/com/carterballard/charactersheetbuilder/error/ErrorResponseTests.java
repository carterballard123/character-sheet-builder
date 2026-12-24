package com.carterballard.charactersheetbuilder.error;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

import com.carterballard.charactersheetbuilder.IntegrationTest;

// Bodies are compared as exact text, so an extra property or leaked detail fails the test.
@IntegrationTest
@ExtendWith(OutputCaptureExtension.class)
class ErrorResponseTests {

	private static final String UNREADABLE = """
			{"error":"The request could not be read. Check its format and values.","fields":{}}""";

	private static final String NOT_FOUND = """
			{"error":"Not found.","fields":{}}""";

	private static final String UNEXPECTED = """
			{"error":"Something went wrong. Please try again later.","fields":{}}""";

	@Autowired
	private RestTestClient client;

	@Autowired
	private SwitchableHealthIndicator healthSwitch;

	@LocalServerPort
	private int port;

	// The blank name breaks two rules (required, length) but gets one message. Asking for
	// German must not change the built-in message for species.
	@Test
	void invalidBodyReportsEveryFieldOnce() {
		ResponseSpec response = client.post().uri("/test/errors/body")
			.header(HttpHeaders.ACCEPT_LANGUAGE, "de")
			.contentType(MediaType.APPLICATION_JSON)
			.body("""
					{"name":"","level":99,"species":" "}""")
			.exchange();
		assertError(response, 400, """
				{"error":"Some fields are not valid.","fields":{"level":"Level must be at most 20",\
				"name":"Name is required","species":"must not be blank"}}""");
	}

	@Test
	void malformedJson() {
		assertError(postHero("{\"name\": oops"), 400, UNREADABLE);
	}

	@Test
	void wrongTypeInJson() {
		assertError(postHero("{\"name\":\"Mira\",\"level\":\"abc\",\"species\":\"Elf\"}"), 400, UNREADABLE);
	}

	// Spring's own message for this case contains class names and the value "abc".
	@Test
	void wrongTypeInQueryObject() {
		assertError(get("/test/errors/query-object?name=Mira&species=Elf&level=abc"), 400, """
				{"error":"Some fields are not valid.","fields":{"level":"This value is not valid."}}""");
	}

	@Test
	void invalidQueryParameter() {
		assertError(get("/test/errors/query-param?page=0"), 400, """
				{"error":"Some fields are not valid.","fields":{"page":"Page must be at least 1"}}""");
	}

	@Test
	void wrongTypeInQueryParameter() {
		assertError(get("/test/errors/query-param?page=abc"), 400, UNREADABLE);
	}

	// %FF is not valid UTF-8. A ready-made URI stops the client from re-encoding the % sign.
	@Test
	void brokenEncodingInQuery() {
		URI uri = URI.create("http://localhost:" + port + "/test/errors/query-param?page=%FF");
		assertError(client.get().uri(uri).exchange(), 400, UNREADABLE);
	}

	// A file upload without the "boundary" that separates its parts.
	@Test
	void brokenFileUpload() {
		ResponseSpec response = client.post().uri("/test/errors/body")
			.contentType(MediaType.MULTIPART_FORM_DATA)
			.body("not a real upload")
			.exchange();
		assertError(response, 400, UNREADABLE);
	}

	@Test
	void unknownUrl() {
		assertError(get("/no-such-page"), 404, NOT_FOUND);
	}

	@Test
	void unknownUrlInBrowser() {
		assertError(getAsBrowser("/no-such-page"), 404, NOT_FOUND);
	}

	@Test
	void wrongMethodKeepsAllowHeader() {
		ResponseSpec response = get("/test/errors/body");
		response.expectHeader().valueEquals(HttpHeaders.ALLOW, "POST");
		assertError(response, 405, """
				{"error":"This method is not supported here.","fields":{}}""");
	}

	@Test
	void wrongContentType() {
		ResponseSpec response = client.post().uri("/test/errors/body")
			.contentType(MediaType.TEXT_PLAIN)
			.body("hello")
			.exchange();
		assertError(response, 415, """
				{"error":"This content type is not supported.","fields":{}}""");
	}

	@Test
	void serviceExceptionChoosesStatusMessageAndFields() {
		assertError(get("/test/errors/service"), 422, """
				{"error":"This hero cannot level up.","fields":{"level":"Level is already 20"}}""");
	}

	// Checks the message and fields survive a browser's Accept header. The 404 test above cannot
	// show that, because /error would answer a 404 with the same general message.
	@Test
	void serviceExceptionInBrowser() {
		assertError(getAsBrowser("/test/errors/service"), 422, """
				{"error":"This hero cannot level up.","fields":{"level":"Level is already 20"}}""");
	}

	// The secret is in the server log, which proves the crash happened, but not in the response.
	@Test
	void unexpectedCrashIsLoggedButNotSent(CapturedOutput log) {
		assertError(get("/test/errors/crash"), 500, UNEXPECTED);
		assertThat(log).contains(ErrorTestController.SECRET);
	}

	@Test
	void crashInFilterIsLoggedButNotSent(CapturedOutput log) {
		assertError(get("/test/filter/crash"), 500, UNEXPECTED);
		assertThat(log).contains(ErrorTestController.SECRET);
	}

	@Test
	void crashInFilterInBrowser() {
		assertError(getAsBrowser("/test/filter/crash"), 500, UNEXPECTED);
	}

	@Test
	void rejectionInFilterKeepsItsStatus() {
		assertError(get("/test/filter/reject"), 403, """
				{"error":"Forbidden","fields":{}}""");
	}

	@Test
	void openingTheErrorPathDirectly() {
		assertError(get("/error"), 404, NOT_FOUND);
	}

	@Test
	void healthKeepsItsOwnFormat() {
		assertHealth(200, "UP");
		healthSwitch.down = true;
		try {
			assertHealth(503, "DOWN");
		}
		finally {
			healthSwitch.down = false; // the app is shared with other tests
		}
	}

	private ResponseSpec get(String uri) {
		return client.get().uri(uri).exchange();
	}

	private ResponseSpec getAsBrowser(String uri) {
		return client.get().uri(uri).accept(MediaType.TEXT_HTML).exchange();
	}

	private ResponseSpec postHero(String json) {
		return client.post().uri("/test/errors/body").contentType(MediaType.APPLICATION_JSON).body(json).exchange();
	}

	private void assertError(ResponseSpec response, int status, String body) {
		response.expectStatus().isEqualTo(status)
			.expectHeader().valueEquals(HttpHeaders.CONTENT_TYPE, "application/json")
			.expectBody(String.class).isEqualTo(body);
	}

	private void assertHealth(int status, String text) {
		get("/actuator/health").expectStatus().isEqualTo(status)
			.expectHeader().valueEquals(HttpHeaders.CONTENT_TYPE, "application/vnd.spring-boot.actuator.v3+json")
			.expectBody(String.class).isEqualTo("{\"groups\":[\"liveness\",\"readiness\"],\"status\":\"" + text + "\"}");
	}

}
