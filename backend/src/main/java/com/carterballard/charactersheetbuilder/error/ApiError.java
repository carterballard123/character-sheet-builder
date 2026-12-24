package com.carterballard.charactersheetbuilder.error;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/**
 * The body of every error response: {"error": "...", "fields": {"name": "Name is required"}}.
 */
public record ApiError(String error, Map<String, String> fields) {

	// Runs on every creation: fields can never be null, and are always in A-Z order.
	public ApiError {
		fields = new TreeMap<>(fields);
	}

	/**
	 * A fixed message per status, so nothing from an exception or the request can get in.
	 */
	static ApiError forStatus(HttpStatusCode status) {
		return new ApiError(messageFor(status), Map.of());
	}

	private static String messageFor(HttpStatusCode status) {
		if (status.is5xxServerError()) {
			return "Something went wrong. Please try again later.";
		}
		return switch (status.value()) {
			case 400 -> "The request could not be read. Check its format and values.";
			case 404 -> "Not found.";
			case 405 -> "This method is not supported here.";
			case 415 -> "This content type is not supported.";
			default -> {
				// Any other status uses its standard name, e.g. "Not Acceptable".
				HttpStatus known = HttpStatus.resolve(status.value());
				yield (known != null) ? known.getReasonPhrase() : "The request failed.";
			}
		};
	}

}
