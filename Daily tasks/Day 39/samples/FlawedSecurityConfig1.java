// TRAINING SAMPLE 1 — INTENTIONALLY FLAWED. DO NOT USE IN PRODUCTION.
@Configuration
@EnableWebSecurity
public class FlawedSecurityConfig1 {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}

// Review prompts:
// 1. Does any endpoint require authentication?
// 2. Is disabling CSRF automatically safe just because this is an API?
// 3. Is there any role-based authorization?
