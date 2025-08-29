package com.example.mockserver.extensions;

import com.github.tomakehurst.wiremock.extension.Parameters;
import com.github.tomakehurst.wiremock.extension.RequestFilterV2;
import com.github.tomakehurst.wiremock.http.Request;
import com.github.tomakehurst.wiremock.stubbing.ServeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CorrelationIdRequestFilter extends RequestFilterV2 {
    private static final Logger log = LoggerFactory.getLogger(CorrelationIdRequestFilter.class);

    @Override
    public String getName() {
        return "correlation-id-request-filter";
    }

    @Override
    public RequestFilterAction filter(Request request, ServeEvent serveEvent, Parameters parameters) {
        String correlationId = request.getHeader("X-Correlation-Id");
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
            request = request.withHeader("X-Correlation-Id", correlationId);
        }

        Map<String, Object> meta = new HashMap<>();
        meta.put("correlationId", correlationId);
        meta.put("method", request.getMethod().getName());
        meta.put("url", request.getUrl());
        meta.put("clientIp", request.getClientIp());
        log.info("{}", meta);

        return RequestFilterAction.continueWith(request);
    }
}


