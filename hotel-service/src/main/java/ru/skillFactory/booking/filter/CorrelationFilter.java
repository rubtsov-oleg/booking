package ru.skillFactory.booking.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationFilter extends OncePerRequestFilter {
    private static final String RID = "X-Request-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String id = req.getHeader(RID);
        if (id == null || id.isBlank()) id = UUID.randomUUID().toString();
        MDC.put(RID, id);
        try {
            res.setHeader(RID, id);
            chain.doFilter(req, res);
        } finally {
            MDC.remove(RID);
        }
    }
}
