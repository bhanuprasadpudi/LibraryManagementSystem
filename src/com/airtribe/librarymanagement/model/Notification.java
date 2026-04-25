package com.airtribe.librarymanagement.model;

import com.airtribe.librarymanagement.enums.NotificationType;

import java.time.LocalDateTime;
import java.util.Objects;

public class Notification {
    private final String notificationId;
    private final String patronId;
    private final String message;
    private final NotificationType type;
    private final LocalDateTime createdAt;
    private boolean read;

    public Notification(String notificationId, String patronId, String message, NotificationType type, LocalDateTime createdAt) {
        this.notificationId = notificationId;
        this.patronId = patronId;
        this.message = message;
        this.type = type;
        this.createdAt = createdAt;
        this.read = false;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getMessage() {
        return message;
    }

    public NotificationType getType() {
        return type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public void markAsRead() {
        this.read = true;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "notificationId='" + notificationId + '\'' +
                ", patronId='" + patronId + '\'' +
                ", message='" + message + '\'' +
                ", type=" + type +
                ", createdAt=" + createdAt +
                ", read=" + read +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Notification)) return false;
        Notification that = (Notification) o;
        return Objects.equals(notificationId, that.notificationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(notificationId);
    }
}