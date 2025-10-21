package com.trustMed.apigateway.filter;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

import org.springframework.cloud.gateway.filter.GlobalFilter;

@Component
public class GlobalJwtAuthFilter implements GlobalFilter, Ordered {

	private static final Logger logger = LoggerFactory.getLogger(GlobalJwtAuthFilter.class);
	
	@Value("${app.jwt.secret}")
	private String jwtSecret;
	
	// paths that don't need auth
//	private static final String[] WHITELIST = new String[] { "/auth/", "/actuator", "/eureka" };
	private static final String[] WHITELIST = new String[] { "/auth/", "/contact/", "/actuator", "/eureka" };

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
		String path = exchange.getRequest().getURI().getPath();
		logger.debug("GlobalJwtAuthFilter: incoming path={}", path);
		
		// Allow preflight and public endpoints
		if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
			logger.debug("Preflight request - allow through");
			return chain.filter(exchange);
        }

		for (String p : WHITELIST) {
			if (path.startsWith(p)) {
				logger.debug("Whitelisted path '{}', skipping token validation", p);
				return chain.filter(exchange);
			}
		}

		// Verify Authorization header
		String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
		try {
			if (authHeader == null || !authHeader.startsWith("Bearer ")) {
				return writeError(exchange, 401, "Missing or invalid Authorization header");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		String token = authHeader.substring(7);
		Claims claims;
		try {
			Key key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
			claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
		} catch (Exception ex) {
			logger.warn("JWT validation failed for path {} : {}", path, ex.getMessage());
			return writeError(exchange, 401, "Invalid or expired token");
		}

		// Optionally check user active status or other claim checks here
		String userName = claims.getSubject();
		String role = claims.get("role", String.class); // ensure AuthService issues "role" claim
		
		// enrich request for downstream services
		ServerWebExchange mutated = exchange.mutate()
				.request(exchange.getRequest().mutate()
				.header("X-User-Name", userName != null ? userName : "")
				.header("X-User-Role", role != null ? role : "")
				.build())
			.build();

		logger.debug("Token valid for user={}, role={}", userName, role);
		return chain.filter(mutated);
	}

	private Mono<Void> writeError(ServerWebExchange exchange, int status, String message) {
		ServerHttpResponse response = exchange.getResponse();
		response.setStatusCode(org.springframework.http.HttpStatus.valueOf(status));
		response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
		
		Map<String, Object> body = Map.of(
			"timestamp", java.time.Instant.now().toString(),
			"status", status,
			"error", HttpStatusText(status),
			"message", message,
			"path", exchange.getRequest().getURI().getPath()
		);

		byte[] bytes;
		try {
			bytes = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsBytes(body);
		}
		catch (com.fasterxml.jackson.core.JsonProcessingException e) {
	        logger.error("Failed to serialize error response", e);
	        bytes = ("{\"status\":" + status + ",\"message\":\"" + message + "\"}")
	                  .getBytes(StandardCharsets.UTF_8);
	    }
		DataBuffer buffer = response.bufferFactory().wrap(bytes);
		return response.writeWith(Mono.just(buffer));
	}

	private String HttpStatusText(int status) {
		// simple mapping
		switch (status) {
			case 401: return "Unauthorized";
			case 403: return "Forbidden";
			case 400: return "Bad Request";
			default: return "Error";
		}
	}

	// run early
	@Override
	public int getOrder() {
		return -100;
	}
}
