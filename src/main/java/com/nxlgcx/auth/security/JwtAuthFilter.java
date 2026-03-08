package com.nxlgcx.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nxlgcx.common.api.ApiResponse;
import com.nxlgcx.common.enums.ResultCode;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    private static final List<String> WHITE_LIST = List.of(
            "/api/v1/auth/login",
            "/error"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestUri = request.getRequestURI();
        if (isWhiteList(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorization = request.getHeader("Authorization");
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            writeUnauthorized(response, "缺少或无效的Authorization头");
            return;
        }

        String token = authorization.substring(7);
        try {
            Claims claims = jwtUtil.parse(token);

            Long userId = ((Number) claims.get("uid")).longValue();
            String username = String.valueOf(claims.get("username"));
            String loginRole = String.valueOf(claims.get("loginRole"));
            @SuppressWarnings("unchecked")
            List<String> roles = claims.get("roles", List.class);
            if (roles == null) {
                roles = Collections.emptyList();
            }

            AuthContext.set(new LoginUser(userId, username, loginRole, roles));

            var authorities = roles.stream()
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                    .toList();
            var authentication = new UsernamePasswordAuthenticationToken(username, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);
        } catch (Exception e) {
            writeUnauthorized(response, "token无效或已过期");
        } finally {
            AuthContext.clear();
            SecurityContextHolder.clearContext();
        }
    }

    private boolean isWhiteList(String requestUri) {
        AntPathMatcher matcher = new AntPathMatcher();
        return WHITE_LIST.stream().anyMatch(pattern -> matcher.match(pattern, requestUri));
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(
                ApiResponse.fail(ResultCode.UNAUTHORIZED.getCode(), message)
        ));
    }
}
