package com.trainday.health_service.infra.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.trainday.health_service.infra.security.JwtAuthFilter;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

import static com.trainday.health_service.domain.models.enums.Role.LAB_TECHNIC;
import static org.springframework.security.web.util.matcher.RegexRequestMatcher.regexMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


        private static final String AUTH = "/auth/*";
        private static final String HEALTYSERVICEPOSTBIO = "/bioimpedance";
        private static final String HEALTYSERVICEGETBIO = "/bioimpedance/**";
        private static final String HEALTYSERVICEPATCHBIO = "/bioimpedance/**";
        private static final String HSANALYSISCLINALPOST = "/clinicalAnalysis";
        private static final String HSANALYSISCLINICALGET = "/clinicalAnalysis/**";
        private static final String TECLABPOST = "/TecLabs/**";
        private static final String TECLABGET = "/TecLabs/**";
        private static final String TECLABPATCH = "/TecLabs/**";
        private static final String TECLABPUT = "/TecLabs/**";
        private static final String TECLABDELETE = "/TecLabs/**";
            private static final String LAB_TECHNIC = "LAB_TECHNIC";
   private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }
    @Bean
    @Order(1)
    public SecurityFilterChain swaggerSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher(swaggerRequestMatcher())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }
    @Bean
    @SuppressWarnings("java:S4502")
    @Order(2)
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
        .csrf(csrf -> csrf.disable())

        .sessionManagement(session ->
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )

        .authorizeHttpRequests(auth -> auth 

             .requestMatchers(
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/swagger-ui.html"
                ).permitAll()

                .requestMatchers(HttpMethod.POST, HEALTYSERVICEPOSTBIO).authenticated()
                .requestMatchers(HttpMethod.GET, HEALTYSERVICEGETBIO).permitAll()
                .requestMatchers(HttpMethod.PATCH, HEALTYSERVICEPATCHBIO).authenticated()
                .requestMatchers(HttpMethod.POST, HSANALYSISCLINALPOST).authenticated()
                .requestMatchers(HttpMethod.GET, HSANALYSISCLINICALGET).permitAll()
                .requestMatchers(HttpMethod.POST, AUTH).permitAll()
                .requestMatchers(HttpMethod.POST, TECLABPOST).hasRole(LAB_TECHNIC)
                .requestMatchers(HttpMethod.GET, TECLABGET).hasRole(LAB_TECHNIC)
                .requestMatchers(HttpMethod.PATCH, TECLABPATCH).hasRole(LAB_TECHNIC)
                .requestMatchers(HttpMethod.PUT, TECLABPUT).hasRole(LAB_TECHNIC)
                .requestMatchers(HttpMethod.DELETE, TECLABDELETE).hasRole(LAB_TECHNIC)


                .anyRequest().authenticated()
        )

          .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

            .build();
    }
    private OrRequestMatcher swaggerRequestMatcher() {
        return new OrRequestMatcher(
                regexMatcher("^/v3/api-docs(/.*)?$"),
                regexMatcher("^/swagger-ui(/.*)?$"),
                regexMatcher("^/swagger-ui\\.html$"),
                regexMatcher("^/swagger-resources(/.*)?$"),
                regexMatcher("^/webjars(/.*)?$"));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
