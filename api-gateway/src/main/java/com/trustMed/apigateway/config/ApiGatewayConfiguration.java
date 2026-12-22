package com.trustMed.apigateway.config;

//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.cloud.gateway.route.RouteLocator;
//
//import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
//import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiGatewayConfiguration {

/*	private static final Logger logger = LoggerFactory.getLogger(ApiGatewayConfiguration.class);

	@Bean
	public RouteLocator getewayRouter(RouteLocatorBuilder builder) {
		logger.debug("Configuring custom route to httpbin.org for testing...");
		return builder.routes()
				.route(p ->p.path("/get")
				.filters(f-> f.addRequestHeader("MyHeader", "MyURI")
						.addRequestParameter("Param", "MyValue"))
				.uri("http://httpbin.org:80"))
				.build();
	}
*/
}

