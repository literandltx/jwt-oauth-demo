package com.literandltx.jwtoauthdemo.ratelimit;

import com.literandltx.jwtoauthdemo.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final InMemoryRateLimiter rateLimiter;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "/actuator/health".equals(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String ip = request.getRemoteAddr();
        if (!StringUtils.hasText(ip)) {
            write(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"status\":\"error\",\"message\":\"Invalid request\"}");
            return;
        }

        Long userId = currentUserId();
        Optional<InMemoryRateLimiter.Rejection> rejection;
        try {
            rejection = rateLimiter.tryAcquire(ip, userId);
        } catch (RuntimeException e) {
            log.error("[RATE LIMIT] storage failure, request allowed", e);
            rejection = Optional.empty();
        }

        if (rejection.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        InMemoryRateLimiter.Type type = rejection.get().type();
        long retryAfter = rejection.get().retryAfterSeconds();
        if (type == InMemoryRateLimiter.Type.USER) {
            log.warn("[RATE LIMIT] USER blocked: {}, limit: {}", userId, type);
        } else {
            log.warn("[RATE LIMIT] IP blocked: {}, limit: {}", ip, type);
        }

        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfter));
        write(response, 429,
                "{\"status\":\"error\",\"message\":\"Too many requests\",\"retryAfter\":" + retryAfter + "}");
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof User user ? user.getId() : null;
    }

    private void write(HttpServletResponse response, int status, String body) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(body);
    }

}
