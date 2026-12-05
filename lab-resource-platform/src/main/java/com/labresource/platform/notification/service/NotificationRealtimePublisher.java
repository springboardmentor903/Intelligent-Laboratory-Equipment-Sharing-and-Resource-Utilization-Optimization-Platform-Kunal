
package com.labresource.platform.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NotificationRealtimePublisher {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationRealtimePublisher.class);

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationRealtimePublisher(
            SimpMessagingTemplate messagingTemplate
    ) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publishUnreadCount(Long userId, long unreadCount) {

        if (userId == null || userId <= 0) {
            return;
        }

        Map<String, Object> payload = Map.of(
                "type", "UNREAD_COUNT_UPDATED",
                "userId", userId,
                "unreadCount", Math.max(0, unreadCount)
        );

        try {
            messagingTemplate.convertAndSend(
                    "/topic/notifications/" + userId,
                    (Object) payload
            );
        } catch (Exception ex) {
            log.warn(
                    "Unable to publish realtime notification count for user {}",
                    userId,
                    ex
            );
        }
    }
}
