package com.skillconnect.course.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Every /api request needs a valid JWT. Reading courses is open to any logged-in user;
 * creating, updating and deleting needs the ADMIN role.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || !request.getRequestURI().startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            reject(response, 401, "Please log in to continue");
            return;
        }
        Claims claims;
        try {
            claims = jwtUtil.parse(header.substring(7));
        } catch (JwtException | IllegalArgumentException e) {
            reject(response, 401, "Your session has expired. Please log in again");
            return;
        }
        String role = claims.get("role", String.class);
        if (!"GET".equalsIgnoreCase(request.getMethod()) && !"ADMIN".equals(role)) {
            reject(response, 403, "Only admins can change courses");
            return;
        }
        request.setAttribute("userId", ((Number) claims.get("userId")).longValue());
        request.setAttribute("role", role);
        chain.doFilter(request, response);
    }

    private void reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
