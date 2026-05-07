package com.energy.user.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

	@Autowired
	private JwtUtil jwtUtil;
	
	 @Override
	    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
	                                    FilterChain chain) throws ServletException, IOException {

	        final String authorizationHeader = request.getHeader("Authorization");

	        String email = null;
	        String jwt = null;
	        String role = null;

	        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
	            jwt = authorizationHeader.substring(7);
	            try {
	                email = jwtUtil.extractEmail(jwt);
	                role = jwtUtil.extractRole(jwt);
	            } catch (Exception e) {
	                logger.warn("JWT Token validation failed: " + e.getMessage());
	            }
	        }

	        if (email != null && role != null
	                && SecurityContextHolder.getContext().getAuthentication() == null) {
	            if (jwtUtil.validateToken(jwt)) {
	                UsernamePasswordAuthenticationToken authToken =
	                        new UsernamePasswordAuthenticationToken(email, null,
	                                Collections.singletonList(new SimpleGrantedAuthority(role)));
	                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
	                SecurityContextHolder.getContext().setAuthentication(authToken);
	            }
	        }

	        chain.doFilter(request, response);
	    }
	
}
