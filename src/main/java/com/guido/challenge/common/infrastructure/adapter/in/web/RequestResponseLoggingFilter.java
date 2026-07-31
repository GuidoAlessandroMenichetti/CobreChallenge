package com.guido.challenge.common.infrastructure.adapter.in.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.AbstractRequestLoggingFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class RequestResponseLoggingFilter extends AbstractRequestLoggingFilter {

	public RequestResponseLoggingFilter() {
		setIncludePayload(true);
		setMaxPayloadLength(10_000);
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
		try {
			super.doFilterInternal(request, wrappedResponse, filterChain);
		}
		finally {
			log.info("RESPONSE {}", payload(wrappedResponse.getContentAsByteArray()));
			wrappedResponse.copyBodyToResponse();
		}
	}

	@Override
	protected boolean shouldLog(HttpServletRequest request) {
		return log.isInfoEnabled();
	}

	@Override
	protected void beforeRequest(HttpServletRequest request, String message) {
	}

	@Override
	protected void afterRequest(HttpServletRequest request, String message) {
		String payload = getMessagePayload(request);
		log.info("REQUEST [{}] {} {}", request.getMethod(), request.getRequestURI(), payload != null ? payload : "");
	}

	private String payload(byte[] content) {
		return content.length == 0 ? "" : new String(content, StandardCharsets.UTF_8);
	}

}
