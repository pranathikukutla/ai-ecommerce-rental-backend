package com.ecommerce.security;

import com.ecommerce.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String token = extractToken(request);
            System.out.println("==> Auth header: " +
                    request.getHeader("Authorization"));
            System.out.println("==> Token: " + token);

            if (StringUtils.hasText(token) && jwtUtil.validateToken(token)) {
                String userId = jwtUtil.extractUserId(token);
                System.out.println("==> UserId: " + userId);

                userRepository.findById(userId).ifPresent(user -> {
                    System.out.println("==> User: " + user.getEmail());
                    if (user.isActive()) {
                        String role = user.getRole() != null
                                ? user.getRole().toUpperCase()
                                : "USER";
                        System.out.println("==> Role: " + role);

                        UsernamePasswordAuthenticationToken auth =
                                new UsernamePasswordAuthenticationToken(
                                        user,
                                        null,
                                        List.of(new SimpleGrantedAuthority(
                                                "ROLE_" + role))
                                );
                        SecurityContextHolder.getContext()
                                .setAuthentication(auth);
                        System.out.println("==> Auth SUCCESS!");
                    }
                });
            } else {
                System.out.println("==> Token invalid or missing!");
            }
        } catch (Exception e) {
            System.out.println("==> Filter ERROR: " + e.getMessage());
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        return null;
    }
}