//package com.trustmed.authService.config;
//
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.servlet.config.annotation.CorsRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//@Configuration
//public class GlobalCorsConfig implements WebMvcConfigurer {
//	@Override
//	public void addCorsMappings(CorsRegistry registry) {
//		registry.addMapping("/**") // Allow all endpoints
//				.allowedOrigins("http://localhost:5173") // React frontend
//				.allowedMethods("GET", "POST", "PUT", "DELETE")
//				.allowedHeaders("*")
//				.allowCredentials(true);
//	}
//}