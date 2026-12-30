package com.taskflow.apigateway.filter.filterChain;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(2)
public class RequestLoggingFilter extends OncePerRequestFilter
{
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    private static final String REQUEST_ID_HEADER = "X-Request-ID";

    @Override
    @Order(2)
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException
    {
        String requestId = (String) request.getAttribute(REQUEST_ID_HEADER);
        long startTime = System.currentTimeMillis();

        log.info(
                "Incoming Request | ID: {} | Method: {} | URI: {}",
                requestId,
                request.getMethod(),
                request.getRequestURI()
        );
        try
        {
            filterChain.doFilter(request, response);
        }
        finally
        {
            long duration = System.currentTimeMillis() - startTime;

            log.info(
                    "Completed Request | ID: {} | Status: {} | Duration: {} ms",
                    requestId,
                    response.getStatus(),
                    duration
            );
        }
    }
}
