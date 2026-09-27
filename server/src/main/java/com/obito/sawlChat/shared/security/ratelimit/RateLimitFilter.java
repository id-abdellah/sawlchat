package com.obito.sawlChat.shared.security.ratelimit;

import java.io.IOException;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.obito.sawlChat.shared.dto.ApiResponse;

import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {
	private final RateLimitService rateLimitService;
	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		String key = getClientKey(request);

		Bucket clientBucket = rateLimitService.resolveBucket(key);

		if (!clientBucket.tryConsume(1)) {
			ApiResponse<Void> responseBody = new ApiResponse<Void>(false, "Too many requests for -> " + key, null);
			response.setContentType("application/json");
			response.setStatus(429);
			response.getWriter().write(mapper.writeValueAsString(responseBody));
			return;
		}

		doFilter(request, response, filterChain);
	}

	/**
	 * The key could be either client IP if the client isn't authenticated
	 * ("/signin, /signup")
	 * or it could be client email if it is authenticated.
	 */
	private String getClientKey(HttpServletRequest request) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication != null && authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken)) {
			return "user:" + authentication.getName();
		}

		return "ip:" + request.getRemoteAddr();
	}
}
