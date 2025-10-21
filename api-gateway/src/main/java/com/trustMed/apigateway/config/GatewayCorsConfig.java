package com.trustMed.apigateway.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
public class GatewayCorsConfig {

	private static final Logger logger = LoggerFactory.getLogger(GatewayCorsConfig.class);
	// ✅ CORS Configuration Bean
	
	// Userd in Servlet based architecture
	
/*	Commented on 25-26 july night
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		logger.debug("Setting up CORS configuration for React frontend");
		CorsConfiguration config = new CorsConfiguration();

		config.setAllowedOrigins(List.of("http://localhost:5173")); // Your React app
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")); // Allow OPTIONS
		config.setAllowedHeaders(List.of("*"));
		config.setAllowCredentials(true);
		
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		
		return source;
	}
*/
	
	// used in Spring cloud based
	@Bean
	@Order(Ordered.HIGHEST_PRECEDENCE)
	public CorsWebFilter corsWebFilter() {
		logger.debug("🔧 Setting up CORS WebFilter for Gateway");

		CorsConfiguration config = new CorsConfiguration();
//		config.setAllowedOrigins(List.of("http://localhost:5173"));
//		config.setAllowedOriginPatterns(List.of("http://localhost:5173")); // ✅ Safe and avoids duplication 

//		Comment Above line and write below line on 30-9-2025
		config.setAllowedOriginPatterns(List.of("http://localhost:5173", "http://127.0.0.1:5173"));

		config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("*"));
		config.setAllowCredentials(true);
		
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		
		return new CorsWebFilter(source);
	}
	
//        config.setAllowedOriginPatterns(List.of("*"));
}
