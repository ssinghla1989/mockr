package com.example.mockserver.extensions;

import com.github.tomakehurst.wiremock.extension.Parameters;
import com.github.tomakehurst.wiremock.extension.ResponseTransformerV2;
import com.github.tomakehurst.wiremock.http.HttpHeader;
import com.github.tomakehurst.wiremock.http.HttpHeaders;
import com.github.tomakehurst.wiremock.http.Request;
import com.github.tomakehurst.wiremock.http.Response;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class DynamicResponseTransformer extends ResponseTransformerV2 {
    @Override
    public String getName() {
        return "dynamic-response-transformer";
    }

    @Override
    public Response transform(Request request, Response response, Parameters parameters) {
        String scenario = request.getHeader("X-Scenario");
        String body = response.getBodyAsString();

        String nowIso = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String uuid = UUID.randomUUID().toString();

        String replaced = body
                .replace("{{nowIso}}", nowIso)
                .replace("{{uuid}}", uuid)
                .replace("{{method}}", request.getMethod().getName())
                .replace("{{path}}", request.getUrl());

        if (scenario != null && !scenario.isBlank()) {
            replaced = replaced.replace("{{scenario}}", scenario);
        }

        Response.Builder builder = Response.Builder.like(response)
                .but()
                .body(replaced.getBytes(StandardCharsets.UTF_8));

        String correlationId = request.getHeader("X-Correlation-Id");
        if (correlationId != null && !correlationId.isBlank()) {
            HttpHeaders headers = response.getHeaders() != null ? response.getHeaders() : new HttpHeaders();
            headers = headers.plus(new HttpHeader("X-Correlation-Id", correlationId));
            builder.headers(headers);
        }

        return builder.build();
    }
}


