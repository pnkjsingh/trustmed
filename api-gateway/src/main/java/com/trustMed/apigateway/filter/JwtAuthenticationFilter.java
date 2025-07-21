package com.trustMed.apigateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.*;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.*;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.*;

import java.nio.charset.StandardCharsets;
import java.security.Key;

import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

	@Value("${app.jwt.secret}")
	private String jwtSecret;
	
	public JwtAuthenticationFilter() {
		super(Config.class);
	}

	@Override
	public GatewayFilter apply(Config config) {
		
		return (exchange, chain) -> {
			ServerHttpRequest request = exchange.getRequest();

			if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
				return onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
			}

			String token = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
			if (token != null && token.startsWith("Bearer ")) {
				token = token.substring(7);
			}

			try {
				Claims claims = getClaimsFromToken(token);

				String userName = claims.getSubject();
				String role = claims.get("role", String.class);
				
				// Append user info in header (to downstream request
				ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
						.header("X-User-Name", userName)
						.header("X-User-Role", role)
						.build();
						
				return chain.filter(exchange.mutate().request(modifiedRequest).build());

			} catch (Exception ex) {
				return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
			}
		};
	}

	private Claims getClaimsFromToken(String token) {
		Key key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
		
		return Jwts.parserBuilder()
				.setSigningKey(key)
				.build()
				.parseClaimsJws(token)
				.getBody();
	}

	private Mono<Void> onError(ServerWebExchange exchange, String errorMessage, HttpStatus status) {
		ServerHttpResponse response = exchange.getResponse();
		response.setStatusCode(status);
		return response.setComplete();
	}

	public static class Config {
		// no custom configuration needed
	}
}
