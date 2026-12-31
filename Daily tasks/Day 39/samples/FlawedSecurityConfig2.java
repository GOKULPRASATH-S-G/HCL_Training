// TRAINING SAMPLE 2 — INTENTIONALLY FLAWED. DO NOT USE IN PRODUCTION.
@Configuration
@EnableWebSecurity
public class FlawedSecurityConfig2 {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(request -> {
                CorsConfiguration config = new CorsConfiguration();
                config.setAllowedOrigins(List.of("*"));
                config.setAllowedMethods(List.of("*"));
                config.setAllowedHeaders(List.of("*"));
                config.setAllowCredentials(true);
                return config;
            }))
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/admin/**").authenticated()
                .anyRequest().permitAll()
            );

        return http.build();
    }
}

// Review prompts:
// 1. Is wildcard origin appropriate with credentials enabled?
// 2. Does authenticated() ensure the caller is an ADMIN?
// 3. Does the session policy match a stateless JWT API?
// 4. Is CSRF treatment justified?
