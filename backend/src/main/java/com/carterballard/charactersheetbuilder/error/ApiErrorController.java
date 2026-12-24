package com.carterballard.charactersheetbuilder.error;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Answers errors raised outside Spring MVC, such as in a filter. Tomcat forwards those to
 * /error. Being an ErrorController, this replaces Spring Boot's own, which sends browsers an
 * HTML page. Pattern: Spring Boot reference, "Error Handling".
 */
@RestController
class ApiErrorController implements ErrorController {

	// No method given, because the forwarded request keeps its own (GET, POST...).
	@RequestMapping("/error")
	ResponseEntity<ApiError> error(HttpServletRequest request) {
		// Tomcat stores the status here. Without one, somebody opened /error directly.
		Integer code = (Integer) request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
		HttpStatusCode status = (code != null) ? HttpStatusCode.valueOf(code) : HttpStatus.NOT_FOUND;
		return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(ApiError.forStatus(status));
	}

}
