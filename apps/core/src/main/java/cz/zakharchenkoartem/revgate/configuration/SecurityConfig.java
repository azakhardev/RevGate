package cz.zakharchenkoartem.revgate.configuration;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import cz.zakharchenkoartem.revgate.repositories.UserRepository;
import cz.zakharchenkoartem.revgate.security.OAuthLoginHandler;
import cz.zakharchenkoartem.revgate.security.SecurityErrorHandler;
import cz.zakharchenkoartem.revgate.security.SessionAuthenticationFilter;
import cz.zakharchenkoartem.revgate.security.SessionCookieService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

        private static final String[] PUBLIC_ENDPOINTS = {
                        "/api/health",
                        "/api/version",
                        "/api/github-app/status",
                        "/api/auth/logout",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/error"
        };

        @Value("${app.cors.allowed-origins}")
        private String allowedOrigins;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http, SessionCookieService sessionCookieService,
                        UserRepository userRepository, SecurityErrorHandler errorHandler,
                        OAuthLoginHandler loginHandler)
                        throws Exception {
                http
                                .cors(Customizer.withDefaults())
                                // The browser sends the session cookie automatically, so changes also need a
                                // CSRF token
                                .csrf(csrf -> csrf.spa())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .oauth2Login(oauth -> oauth
                                                .successHandler(loginHandler)
                                                .failureHandler(loginHandler))
                                .logout(AbstractHttpConfigurer::disable) // Replaced by AuthController
                                .exceptionHandling(exceptions -> exceptions
                                                .authenticationEntryPoint(errorHandler)
                                                .accessDeniedHandler(errorHandler))
                                .addFilterBefore(
                                                new SessionAuthenticationFilter(sessionCookieService, userRepository,
                                                                errorHandler,
                                                                publicEndpoints()),
                                                AnonymousAuthenticationFilter.class)
                                // Role rules belong to the controllers (@PreAuthorize)
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                                                .anyRequest().authenticated());

                return http.build();
        }

        private static RequestMatcher publicEndpoints() {
                PathPatternRequestMatcher.Builder paths = PathPatternRequestMatcher.withDefaults();
                return new OrRequestMatcher(Arrays.stream(PUBLIC_ENDPOINTS)
                                .<RequestMatcher>map(paths::matcher)
                                .toList());
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration config = new CorsConfiguration();
                List<String> origins = Arrays.stream(allowedOrigins.split(","))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .toList();

                config.setAllowedOrigins(origins);
                config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "QUERY"));
                config.setAllowedHeaders(List.of("*"));
                config.setAllowCredentials(true); // Required because of `withCredentials: true` in Axios

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", config);
                return source;
        }
}