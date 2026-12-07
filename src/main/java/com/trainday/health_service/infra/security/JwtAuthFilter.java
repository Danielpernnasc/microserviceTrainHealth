package com.trainday.health_service.infra.security;

import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.trainday.health_service.domain.models.enums.Role;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

      private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

      private final JwtService jwtService;

      public JwtAuthFilter(JwtService jwtService){
        this.jwtService = jwtService;
      }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

         try{

                if(jwtService.isTokenValid(token)){
                    String cpf = jwtService.extractCpf(token);
                    String role = jwtService.extractRole(token);

                    if (role == null && cpf != null) {
                        try {
                            Role.fromValue(cpf);
                            role = cpf;
                            cpf = jwtService.extractUserId(token);
                        } catch (IllegalArgumentException ignored) {
                            // token is in the new format and cpf is really a cpf
                        }
                    }

                    List<SimpleGrantedAuthority> authorities = role == null
                            ? Collections.emptyList()
                            : List.of(new SimpleGrantedAuthority("ROLE_" + role));

                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(cpf, null, authorities);

                    SecurityContextHolder.getContext().setAuthentication(auth);
                }

            } catch (Exception e){
                log.warn("Invalid JWT token: {}", e.getMessage());
            }

            filterChain.doFilter(request, response);

      }

}
