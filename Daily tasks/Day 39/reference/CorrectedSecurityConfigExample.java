// Illustrative correction for a stateless JWT API.
// Adapt public paths and role rules to the actual application.
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            JwtAuthenticationFilter jwtFilter) throws Exception {
        http
            // Appropriate only when authentication is exclusively via bearer tokens,
            // not automatically safe for cookie/session-based browser authentication.
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/register", "/auth/login", "/actuator/health").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

// CORS should be configured separately with exact trusted origins, for example:
// config.setAllowedOrigins(List.of("http://localhost:5173"));
// config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
// config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
// Do not set allowCredentials(true) together with wildcard origins.
