package com.example.bankcards.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtTokenGenerator jwtTokenGenerator;
    private final UserDetailsForSecurityService userDetailsForSecurityService;

    @Autowired
    public JwtFilter(JwtTokenGenerator jwtTokenGenerator, UserDetailsForSecurityService userDetailsService) {
        this.jwtTokenGenerator = jwtTokenGenerator;
        this.userDetailsForSecurityService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            try {
                Claims claims = jwtTokenGenerator.parse(token);
                String username = claims.getSubject();
                Number userID = claims.get("uid", Number.class);

                UserDetails userDetails = userDetailsForSecurityService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                if (userID != null) authentication.setDetails(userID.longValue());

                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
            }
        }
        chain.doFilter(request, response);
    }

}
