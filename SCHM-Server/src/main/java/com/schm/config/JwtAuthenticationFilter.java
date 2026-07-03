package com.schm.config;

import com.schm.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = request.getHeader("Authorization");

        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);

            try {
                String username = jwtUtil.getUsernameFromToken(token);
                String userType = jwtUtil.getUserTypeFromToken(token);
                Long userId = jwtUtil.getUserIdFromToken(token);

                if (username != null) {
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + userType);
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    new UserPrincipal(userId, username, userType),
                                    null,
                                    Collections.singletonList(authority)
                            );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                logger.error("JWT Token validation failed", e);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"登录已过期，请重新登录\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    public static class UserPrincipal {
        private Long id;
        private String username;
        private String userType;

        public UserPrincipal(Long id, String username, String userType) {
            this.id = id;
            this.username = username;
            this.userType = userType;
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getUserType() { return userType; }
    }
}
