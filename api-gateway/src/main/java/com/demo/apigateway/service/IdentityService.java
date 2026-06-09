package com.demo.apigateway.service;


import com.demo.apigateway.dto.ApiResponse;
import com.demo.apigateway.dto.req.IntrospectRequest;
import com.demo.apigateway.dto.res.IntrospectResponse;
import com.demo.apigateway.repository.IdentityCilent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IdentityService {

    IdentityCilent identityCilent;

    public Mono<ApiResponse<IntrospectResponse>> introspect(String token) {
        return identityCilent.introspect(IntrospectRequest.builder()
                        .token(token)
                .build());
    }
}
