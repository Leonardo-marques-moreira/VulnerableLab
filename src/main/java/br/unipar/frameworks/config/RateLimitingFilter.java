package br.unipar.frameworks.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final Map<String, FixedWindowCounter> counters = new ConcurrentHashMap<>();
    private final int maxRequests;
    private final long windowSeconds;

    public RateLimitingFilter(
            @Value("${app.security.rate-limit.requests}") int maxRequests,
            @Value("${app.security.rate-limit.window-seconds}") long windowSeconds) {
        this.maxRequests = maxRequests;
        this.windowSeconds = windowSeconds;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String key = request.getRemoteAddr() + ":" + request.getRequestURI();
        FixedWindowCounter counter = counters.computeIfAbsent(key, ignored -> new FixedWindowCounter());

        synchronized (counter) {
            long now = Instant.now().getEpochSecond();
            if (now >= counter.windowStart + windowSeconds) {
                counter.windowStart = now;
                counter.requests = 0;
            }

            counter.requests++;
            if (counter.requests > maxRequests) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("""
                        {"error":"TooManyRequests","message":"Limite de requisicoes excedido. Tente novamente em instantes."}
                        """.trim());
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private static final class FixedWindowCounter {
        private long windowStart = Instant.now().getEpochSecond();
        private int requests;
    }
}
