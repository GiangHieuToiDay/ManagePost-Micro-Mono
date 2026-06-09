package com.demo.notificationservice.config;

import com.demo.notificationservice.dto.NotificationEvent;
import com.demo.notificationservice.entity.Notification;
import com.demo.notificationservice.entity.SendEmailEvent;
import com.demo.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Component này dùng để lắng nghe (Consume) các message từ Kafka.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final NotificationService notificationService;

    /**
     * Hàm này sẽ tự động chạy mỗi khi có message mới trong topic "send-email".
     * @param event: Dữ liệu JSON nhận được sẽ được tự động map vào object NotificationEvent.
     */
    @KafkaListener(topics = "send-email")
    public void consume(NotificationEvent event) {
        log.info("Received event: {}", event);

        // Chuyển đổi từ Event (DTO) sang Entity Notification để lưu vào database
        Notification notification = Notification.builder()
                .to(event.getRecipient())
                .tittel(event.getSubject())
                .message(event.getBody())
                .build();

        // Gọi service để thực hiện gửi mail thực tế (SMTP) và lưu log
        notificationService.sendEmail(notification);
    }
}
