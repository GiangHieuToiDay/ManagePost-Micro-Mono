package com.devteria.identity.service;

import com.devteria.event.dto.NotificationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Service này chịu trách nhiệm gửi (Produce) message lên Kafka.
 */
@Service
@RequiredArgsConstructor
public class NotificationProducer {

    /**
     * KafkaTemplate: Công cụ hỗ trợ của Spring để tương tác với Kafka.
     * <String, NotificationEvent>: Key là String, Value là object NotificationEvent (sẽ được tự động convert sang JSON).
     */
    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    /**
     * Gửi message thông báo gửi email vào Kafka.
     * @param event: Chứa thông tin về người nhận, tiêu đề, nội dung email.
     */
    public void send(NotificationEvent event) {
        // Gửi dữ liệu vào topic có tên là "send-email"
        kafkaTemplate.send("send-email", event);
    }

}
