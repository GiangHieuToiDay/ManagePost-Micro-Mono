package com.demo.apigateway.repository;

import com.demo.apigateway.dto.ApiResponse;
import com.demo.apigateway.dto.req.IntrospectRequest;
import com.demo.apigateway.dto.res.IntrospectResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;
import reactor.core.publisher.Mono;

public interface IdentityCilent {

    @PostExchange(url = "/auth/introspect", contentType = MediaType.APPLICATION_JSON_VALUE)
    Mono<ApiResponse<IntrospectResponse>> introspect(@RequestBody IntrospectRequest introspectRequest);

}
