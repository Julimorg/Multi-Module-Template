package com.ecommerce.module.notification.service;

import com.corundumstudio.socketio.SocketIOServer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RealtimeNotificationService {

    private final SocketIOServer socketIOServer;

    /**
     * Gửi notification đến 1 user cụ thể
     * Client cần join room theo userId khi connect
     */
    public void sendToUser(String userId, String event, String message) {
        socketIOServer.getRoomOperations(userId)
                .sendEvent(event, Map.of(
                        "message",   message,
                        "timestamp", System.currentTimeMillis()
                ));
        log.debug("Realtime sent: userId={}, event={}", userId, event);
    }

    /**
     * Broadcast đến tất cả client đang kết nối
     * Dùng cho thông báo hệ thống, flash sale, v.v...
     */
    public void broadcast(String event, Object data) {
        socketIOServer.getBroadcastOperations().sendEvent(event, data);
        log.debug("Broadcast sent: event={}", event);
    }
}
