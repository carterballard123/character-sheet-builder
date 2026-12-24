package com.carterballard.charactersheetbuilder.error;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

// Fails before Spring MVC is reached, for two test URLs only. Never packaged (src/test).
@Component
class ErrorTestFilter extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		switch (request.getRequestURI()) {
			case "/test/filter/crash" -> throw new IllegalStateException(ErrorTestController.SECRET);
			case "/test/filter/reject" -> response.sendError(403, ErrorTestController.SECRET);
			default -> chain.doFilter(request, response);
		}
	}

}
