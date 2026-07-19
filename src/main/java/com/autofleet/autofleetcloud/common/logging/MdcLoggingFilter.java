package com.autofleet.autofleetcloud.common.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.util.UUID;

@Component
@Slf4j
public class MdcLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // 1. Generate a Trace ID (for request tracing across the app)
            String traceId = UUID.randomUUID().toString();
            MDC.put("traceId", traceId);

            // 2. Add Client IP
            String clientIp = request.getRemoteAddr();
            if (request.getHeader("X-Forwarded-For") != null) {
                clientIp = request.getHeader("X-Forwarded-For").split(",")[0];
            }
            MDC.put("clientIp", clientIp);

            // 3. Add Authenticated User (if any)
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                MDC.put("userId", auth.getName());
            }

            // 4. Add Request Method and Path (optional)
            MDC.put("method", request.getMethod());
            MDC.put("path", request.getRequestURI());

            // Log the incoming request (optional)
            log.info("Incoming request: {} {}", request.getMethod(), request.getRequestURI());

            // Continue the filter chain
            filterChain.doFilter(request, response);

        } finally {
            // 5. Clear MDC to prevent context leakage between threads
            MDC.clear();
        }
    }
}