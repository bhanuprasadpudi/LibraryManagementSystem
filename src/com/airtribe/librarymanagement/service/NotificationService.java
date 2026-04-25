package com.airtribe.librarymanagement.service;

import com.airtribe.librarymanagement.enums.NotificationType;
import com.airtribe.librarymanagement.model.Notification;
import com.airtribe.librarymanagement.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class NotificationService {
    private static final Logger LOGGER = Logger.getLogger(NotificationService.class.getName());
    private final Map<String, List<Notification>> notificationsByPatron = new HashMap<>();

    public Notification notifyPatron(String patronId, String message, NotificationType type) {
        Notification notification = new Notification(
                IdGenerator.generateNotificationId(),
                patronId,
                message,
                type,
                LocalDateTime.now()
        );
        notificationsByPatron.computeIfAbsent(patronId, key -> new ArrayList<>()).add(notification);
        LOGGER.info("Notification sent to patron " + patronId + ": " + message);
        System.out.println("[NOTIFICATION] " + notification);
        return notification;
    }

    public Notification notifyReservationReady(String patronId, String isbn, String message) {
        return notifyPatron(patronId, message, NotificationType.RESERVATION_READY);
    }

    public Notification notifyBookAvailable(String patronId, String isbn, String message) {
        return notifyPatron(patronId, message, NotificationType.BOOK_AVAILABLE);
    }

    public Notification notifyOverdue(String patronId, String isbn, String message) {
        return notifyPatron(patronId, message, NotificationType.OVERDUE_ALERT);
    }

    public List<Notification> getNotificationsForPatron(String patronId) {
        return new ArrayList<>(notificationsByPatron.getOrDefault(patronId, Collections.emptyList()));
    }
}