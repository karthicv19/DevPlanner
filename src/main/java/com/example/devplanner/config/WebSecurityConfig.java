package com.example.devplanner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
	@Bean
	public SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			AuthenticationProvider authenticationProvider) throws Exception {
		http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session ->
					session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authenticationProvider(authenticationProvider)
				.authorizeHttpRequests(auth -> auth
					.requestMatchers(
							"/auth/register",
							"/auth/login"
					).permitAll()
					.anyRequest().authenticated()
			)
			.oauth2ResourceServer(oauth2 ->
				oauth2.jwt(Customizer.withDefaults())
			);
		
		return http.build();
	}
}
