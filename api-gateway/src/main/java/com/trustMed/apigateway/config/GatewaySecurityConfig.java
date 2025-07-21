package com.trustMed.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
public class GatewaySecurityConfig {

//	@Bean
//	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//		return http
//				.csrf(csrf -> csrf.disable()) // ✅ Disable CSRF
//				.authorizeHttpRequests(auth -> auth
//						.requestMatchers("/auth/**").permitAll()  // Allow login/register
//						.anyRequest().authenticated())            // Secure other paths
//				.build();
//	}
	
	@Bean
		public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
			return http
				.csrf(csrf -> csrf.disable())
				.authorizeExchange(exchanges -> exchanges
					.pathMatchers("/auth/**").permitAll()
					.anyExchange().authenticated())
				.build();
		}
}
