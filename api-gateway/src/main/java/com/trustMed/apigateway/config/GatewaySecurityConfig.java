package com.trustMed.apigateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
public class GatewaySecurityConfig {

	private static final Logger logger = LoggerFactory.getLogger(GatewaySecurityConfig.class);

	@Bean
		public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
			logger.debug("Applying gateway security filters...");
			return http
				.csrf(csrf -> csrf.disable())
				.authorizeExchange(exchanges -> exchanges
						.pathMatchers("/auth/**").permitAll()	//public endpoint
//						.pathMatchers("/user/**").permitAll()
//						.pathMatchers("/user/**").authenticated()  // ✅ ADD THIS any thing else need to be authenticate
//						.pathMatchers("/claim/**", "/doctor/**", "/insured/**", "/report/**").authenticated()
//						.anyExchange().denyAll())
						.anyExchange().authenticated())
				.build();
		}
}
