package com.demo.notificationservice.service;


import com.demo.notificationservice.entity.Notification;
import com.demo.notificationservice.exception.AppException;
import com.demo.notificationservice.exception.ErrorCode;
import com.demo.notificationservice.repository.NotificationRepository;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.ApiException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class NotificationService {

    MailService mailService;
    NotificationRepository notificationRepository;

    public void sendEmail(Notification notification) {
        try {
            mailService.sendMail(
                    notification.getTo(),
                    notification.getTittel(),
                    notification.getMessage()
            );

            notification.setStatus("SENT");
        } catch (Exception e) {
            notification.setStatus("FAILED");
            throw new AppException(ErrorCode.CANOT_SEND_EMAIL);
        } finally {
            notification.setSentAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }
    }

}
