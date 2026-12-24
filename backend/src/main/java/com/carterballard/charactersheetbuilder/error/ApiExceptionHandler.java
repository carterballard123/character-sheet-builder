package com.carterballard.charactersheetbuilder.error;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.tomcat.util.http.InvalidParameterException;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns every exception raised inside Spring MVC into an {@link ApiError}. The base class
 * already knows the right status and headers for Spring's own exceptions (404, 405, 415...).
 * Pattern: Spring Framework reference, "Error Responses".
 * Errors outside Spring MVC, such as in a filter, go to {@link ApiErrorController}.
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	// If a field breaks several rules, "is required" is the most useful one to report.
	private static final Set<String> REQUIRED_RULES = Set.of("NotNull", "NotBlank", "NotEmpty");

	@ExceptionHandler
	ResponseEntity<Object> handleApiException(ApiException ex, WebRequest request) {
		return handleExceptionInternal(ex, ex.toApiError(), new HttpHeaders(), ex.getStatus(), request);
	}

	// Broken encoding in the query string (?page=%zz) and broken file uploads. The base class
	// does not know these two, so without this the caller's mistake would count as our crash.
	@ExceptionHandler({ InvalidParameterException.class, MultipartException.class })
	ResponseEntity<Object> handleUnreadableRequest(Exception ex, WebRequest request) {
		return handleExceptionInternal(ex, null, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
	}

	// Everything without a more specific handler, so any bug ends up here.
	@ExceptionHandler
	ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
		return handleExceptionInternal(ex, null, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
	}

	// @Valid on a request body or on an object built from query parameters.
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, MessageSourceResolvable> errors = new HashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			errors.merge(error.getField(), error, ApiExceptionHandler::moreImportant);
		}
		return handleExceptionInternal(ex, validationError(errors), headers, status, request);
	}

	// Rules written directly on controller parameters, e.g. @RequestParam @Min(1) int page.
	@Override
	protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		if (ex.isForReturnValue()) {
			// Our own response broke a rule: a bug, not the user's mistake.
			return handleExceptionInternal(ex, null, headers, status, request);
		}
		Map<String, MessageSourceResolvable> errors = new HashMap<>();
		for (ParameterValidationResult result : ex.getParameterValidationResults()) {
			for (MessageSourceResolvable error : result.getResolvableErrors()) {
				String name = (error instanceof FieldError fieldError) ? fieldError.getField()
						: result.getMethodParameter().getParameterName();
				errors.merge(name, error, ApiExceptionHandler::moreImportant);
			}
		}
		return handleExceptionInternal(ex, validationError(errors), headers, status, request);
	}

	// Every handler, ours and the base class's, ends here, so the shape is decided in one place.
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		if (status.is5xxServerError()) {
			logger.error("Request failed with status " + status.value(), ex);
		}
		// Copied to keep what the base class set, such as Allow for a 405.
		HttpHeaders jsonHeaders = HttpHeaders.copyOf(headers);
		// Set explicitly: otherwise Spring looks at the Accept header, and a browser asks for HTML.
		jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
		ApiError apiError = (body instanceof ApiError given) ? given : ApiError.forStatus(status);
		return super.handleExceptionInternal(ex, apiError, jsonHeaders, status, request);
	}

	private static ApiError validationError(Map<String, MessageSourceResolvable> errors) {
		Map<String, String> fields = new HashMap<>();
		errors.forEach((name, error) -> fields.put(name, messageFor(error)));
		return new ApiError("Some fields are not valid.", fields);
	}

	private static String messageFor(MessageSourceResolvable error) {
		// A value of the wrong type. Spring's own text would contain class names and the value.
		if (error instanceof FieldError fieldError && fieldError.isBindingFailure()) {
			return "This value is not valid.";
		}
		return error.getDefaultMessage();
	}

	// The validator returns broken rules in no fixed order, so choose the same one every time:
	// "is required" rules first, then A-Z by message.
	private static MessageSourceResolvable moreImportant(MessageSourceResolvable a, MessageSourceResolvable b) {
		Comparator<MessageSourceResolvable> order = Comparator
			.comparing((MessageSourceResolvable error) -> !isRequiredRule(error))
			.thenComparing(ApiExceptionHandler::messageFor);
		return (order.compare(a, b) <= 0) ? a : b;
	}

	private static boolean isRequiredRule(MessageSourceResolvable error) {
		// Spring lists codes from most to least specific; the last one is the rule's name.
		List<String> codes = List.of(error.getCodes());
		return REQUIRED_RULES.contains(codes.getLast());
	}

}
