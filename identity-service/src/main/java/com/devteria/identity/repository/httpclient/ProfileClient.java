package com.devteria.identity.repository.httpclient;

import com.devteria.identity.configuration.AuthenticationRequestInterceptor;
import com.devteria.identity.dto.request.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.devteria.identity.dto.request.ProfileCreationRequest;
import com.devteria.identity.dto.response.UserProfileResponse;

/**
 * FeignClient dùng để gọi API từ service khác một cách dễ dàng.
 * name: Tên định danh của client.
 * url: Địa chỉ URL của service đích, được cấu hình trong file application.yaml.
 * configuration: Lớp cấu hình bổ sung (vd: để tự động đính kèm Token vào header).
 */
@FeignClient(name = "profile-service", url = "${app.services.profile}",
        configuration = { AuthenticationRequestInterceptor.class })
public interface ProfileClient {
    
    /**
     * Gọi API POST tạo profile bên Profile Service.
     * @PostMapping: Xác định method HTTP và endpoint đích.
     * produces: Định dạng dữ liệu trả về là JSON.
     * @RequestBody: Dữ liệu JSON gửi đi sẽ được lấy từ object ProfileCreationRequest.
     */
    @PostMapping(value = "/internal/user", produces = MediaType.APPLICATION_JSON_VALUE)
    ApiResponse<UserProfileResponse> createProfile(@RequestBody ProfileCreationRequest request);
}
