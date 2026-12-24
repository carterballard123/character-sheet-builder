package com.carterballard.charactersheetbuilder.error;

import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * Thrown by services to answer with a chosen status. The message and fields are sent to the
 * user as they are, so never put exception text or other internals in them.
 */
public class ApiException extends RuntimeException {

	private final HttpStatus status;

	// transient: exceptions are serializable, a Map field may not be. We never serialize it.
	private final transient Map<String, String> fields;

	public ApiException(HttpStatus status, String message) {
		this(status, message, Map.of());
	}

	public ApiException(HttpStatus status, String message, Map<String, String> fields) {
		super(message);
		this.status = status;
		this.fields = Map.copyOf(fields);
	}

	HttpStatus getStatus() {
		return status;
	}

	ApiError toApiError() {
		return new ApiError(getMessage(), fields);
	}

}
