

package com.trustMed.apigateway.config;

//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//import com.trustMed.apigateway.filter.GlobalJwtAuthFilter;

@Configuration
public class RouteConfig {

//	private static final Logger logger = LoggerFactory.getLogger(RouteConfig.class);

	@Bean
	public RouteLocator routes(RouteLocatorBuilder builder) {
	    return builder.routes()
	        // AuthService - public (no JWT required)
	        .route("auth-service", r -> r.path("/auth/**")
	            .uri("lb://authservice"))

	        // ContactUsService - public
	        .route("contactus-service", r -> r.path("/contact/**")
	            .uri("lb://contactusservice"))

	        // UserService - secured
	        .route("user-service", r -> r.path("/user/**")
	            .uri("lb://userservice"))

	        // ClaimService - secured
	        .route("claim-service", r -> r.path("/claim/**")
	            .uri("lb://claimservice"))

	        // DoctorQuestionnaireService - secured
	        .route("doctor-questionnaire-service", r -> r.path("/doctor/**")
	            .uri("lb://doctorquestionnaireservice"))
	        
	        .route("report-service", r -> r.path("/report/**")
	        	    .uri("lb://reportservice"))
	        
	        .build();
	}
	/*
	@Bean
	public RouteLocator gatewayRoutes(RouteLocatorBuilder builder, JwtAuthenticationFilter jwtFilter) {
		return builder.routes()
				.route("auth-service", r -> r.path("/auth/**")
						.uri("lb://authService"))
				.route("user-service", r -> r.path("/user/**")
					    .filters(f -> f
					        .filter(jwtFilter.apply(new JwtAuthenticationFilter.Config()))
//					        .rewritePath("/user/(?<remaining>.*)", "/${remaining}")) // Remove prefix when forwarding
					    ).uri("lb://userService"))
				// Add other service routes similarly (insurance, claim, etc.)
				.build();
	}
	*/
/*	@Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder, GlobalJwtAuthFilter jwtFilter) {
		logger.info("🔁 Initializing gateway routes...");
        return builder.routes()
                .route("auth-service", r -> r
                        .path("/auth/**")
                        .filters(f -> {
                            logger.info("📡 Routing to authService");
                            return f;
                        })
                        .uri("lb://authService"))

                .route("claimService", r -> r
                        .path("/claim/**")
                        .filters(f -> {
                            logger.info("📡 Routing to claimService");
                            return f.filter(jwtFilter.apply(new GlobalJwtAuthFilter.Config()));
                        })
                        .uri("lb://claimservice"))

                .route("doctor-questionnaire", r -> r
                        .path("/doctor/**")
                        .filters(f -> {
                            logger.info("📡 Routing to doctorquestionnaireservice");
                            return f.filter(jwtFilter.apply(new GlobalJwtAuthFilter.Config()));
                        })
                        .uri("lb://doctorquestionnaireservice"))

                .route("insured-service", r -> r
                        .path("/insured/**")
                        .filters(f -> {
                            logger.info("📡 Routing to insuredService");
                            return f.filter(jwtFilter.apply(new GlobalJwtAuthFilter.Config()));
                        })
                        .uri("lb://insuredservice"))

                .route("user-service", r -> r
                        .path("/user/**")
                        .filters(f -> {
                            logger.info("📡 Routing to userService");
                            return f.filter(jwtFilter.apply(new GlobalJwtAuthFilter.Config()));
                        })
                        .uri("lb://userService"))

                .route("report-service", r -> r
                        .path("/report/**")
                        .filters(f -> {
                            logger.info("📡 Routing to reportService");
                            return f.filter(jwtFilter.apply(new GlobalJwtAuthFilter.Config()));
                        })
                        .uri("lb://reportservice"))

                .build();
    }
*/
}
