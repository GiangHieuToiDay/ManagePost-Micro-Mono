package com.demo.apigateway.configuaration;

import com.demo.apigateway.repository.IdentityCilent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.List;

@Configuration
public class WebClientConfiguration {

    /**
     * Tạo Bean WebClient.Builder để có thể dùng chung cấu hình ở nhiều nơi.
     */
    @Bean
    WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    /**
     * Khởi tạo IdentityClient bằng cách sử dụng HttpServiceProxyFactory của Spring.
     * Đây là cách mới trong Spring Boot 3 giúp gọi API theo kiểu Interface (giống Feign nhưng cho WebClient).
     */
    @Bean
    IdentityCilent identityCilent(WebClient.Builder webClientBuilder) {
        // Cấu hình WebClient trỏ đến Identity Service
        WebClient webClient = webClientBuilder
                .baseUrl("http://localhost:8080/identity")
                .build();

        // Tạo Proxy từ interface IdentityCilent
        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(WebClientAdapter.create(webClient))
                .build();

        return factory.createClient(IdentityCilent.class);
    }

    /**
     * Cấu hình CORS (Cross-Origin Resource Sharing) cho toàn bộ hệ thống qua Gateway.
     * Giúp Front-end gọi được API mà không bị trình duyệt chặn.
     */
    @Bean
    public CorsWebFilter corsFilter() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Cho phép tất cả các nguồn (Origin) gọi tới API
        configuration.setAllowedOrigins(List.of("*"));

        // Cho phép tất cả các loại Header
        configuration.setAllowedHeaders(List.of("*"));

        // Cho phép tất cả các phương thức HTTP (GET, POST, PUT, DELETE,...)
        configuration.setAllowedMethods(List.of("*"));

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        // Áp dụng cấu hình CORS cho tất cả các đường dẫn (/**)
        source.registerCorsConfiguration("/**", configuration);

        return new CorsWebFilter(source);
    }


}