package com.jikgwan.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 알림 내역을 저장합니다. 푸시(FCM/APNs) 발송은 다음 단계에서 이 자리에 붙입니다. */
@Component
@RequiredArgsConstructor
public class Notifier {

    private final NotificationRepository repository;

    public void send(Long userId, NotificationType type, String title, String body, Long postId) {
        repository.save(new Notification(userId, type, title, body, "POST", postId));
    }
}
