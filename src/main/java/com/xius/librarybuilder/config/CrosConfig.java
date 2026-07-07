package com.xius.librarybuilder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

@Configuration
public class CrosConfig {

	@Bean
	public CorsFilter corsFilter() {

		CorsConfiguration config = new CorsConfiguration();

		// Allow frontend URLs
		config.setAllowedOriginPatterns(Arrays.asList("*"));

		// Allow credentials
		config.setAllowCredentials(true);

		// Allow headers
		config.setAllowedHeaders(
				Arrays.asList("Origin", "Content-Type", "Accept", "Authorization", "X-Requested-With"));

		// Allow HTTP methods
		config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

		// Expose headers if needed
		config.setExposedHeaders(Arrays.asList("Authorization", "Content-Disposition"));

		// Apply configuration to all endpoints
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

		source.registerCorsConfiguration("/**", config);

		return new CorsFilter(source);
	}
}