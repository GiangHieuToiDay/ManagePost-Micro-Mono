package com.demo.apigateway.configuaration;

import com.demo.apigateway.dto.ApiResponse;
import com.demo.apigateway.service.IdentityService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.handler.codec.http.HttpResponseStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
//import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


import java.util.Arrays;
import java.util.List;


/**
 * GlobalFilter: Bộ lọc áp dụng cho TẤT CẢ các request đi qua Gateway.
 * Ordered: Xác định thứ tự ưu tiên của filter này (giá trị càng thấp càng chạy sớm).
 */
@Component
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationFilter implements GlobalFilter, Ordered {

    IdentityService identityService;
    ObjectMapper objectMapper;

    // Danh sách các API không cần kiểm tra Token (Public APIs)
    @NonFinal
    private String [] publicEnpoint = {
            "/identity/auth/token",
            "/identity/users/registration"
    };


    @NonFinal
    @Value("${app.api-prefix}")
    private String apiPrefix;

    /**
     * Logic chính để kiểm tra Authentication.
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        log.info("Entering Authentication Filter");
        
        // 1. Kiểm tra xem request có thuộc danh sách Public Endpoint hay không
        if (isPublicEndpoint(exchange.getRequest())) {
            return chain.filter(exchange); // Cho đi tiếp mà không cần check token
        }

        // 2. Lấy JWT Token từ Header "Authorization"
        List<String> authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION);

        // Nếu không có header Authorization -> Trả về lỗi 401
        if (CollectionUtils.isEmpty(authHeader)) {
            return unAuthenticated(exchange.getResponse());
        }

        // Loại bỏ tiền tố "Bearer " để lấy token thuần túy
        String  token = authHeader.get(0).replace("Bearer ", "");
        log.info("Token detected: {}", token);

        // 3. Gọi Identity Service để Verify (Introspect) Token
        return identityService.introspect(token).flatMap(introspectResponseApiResponse -> {
            // Nếu token hợp lệ -> Cho phép request đi tiếp tới Service đích
            if( introspectResponseApiResponse.getResult().isValid())
                return chain.filter(exchange);
            else
                // Token không hợp lệ -> Trả về lỗi 401
                return unAuthenticated(exchange.getResponse());
        }).onErrorResume(throwable -> unAuthenticated(exchange.getResponse())); // Xử lý khi có lỗi gọi service
    }

    @Override
    public int getOrder() {
        // Thứ tự ưu tiên cao nhất để chạy trước các filter khác
        return -1;
    }

    /**
     * Kiểm tra endpoint hiện tại có nằm trong danh sách cho phép (Public) không.
     */
    private boolean isPublicEndpoint(ServerHttpRequest request) {
        return Arrays.stream(publicEnpoint).anyMatch(s -> request.getURI().getPath().matches(apiPrefix+s));
    }

    /**
     * Helper dùng để tạo response lỗi 401 Unauthorized khi token sai hoặc thiếu.
     */
    Mono<Void> unAuthenticated(ServerHttpResponse response) {
        ApiResponse<?> apiResponse = ApiResponse.builder()
                .code(1401)
                .message("Unauthorized")
                .build();

        String body = null;
        try{
            body = objectMapper.writeValueAsString(apiResponse);
        }catch (Exception  e ){
            throw new RuntimeException();
        }

        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");

        byte[] bytes = body.getBytes();
        DataBuffer buffer = response.bufferFactory().wrap(bytes);

        return response.writeWith(Mono.just(buffer));
    }


}
