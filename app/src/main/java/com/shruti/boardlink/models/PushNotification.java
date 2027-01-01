
package com.shruti.boardlink.models;

public class PushNotification {

    private String notificationId;
    private String title;
    private String message;
    private String sentDate;
    private String notificationType;

    public PushNotification() {
    }

    public PushNotification(String notificationId, String title,
                            String message, String sentDate,
                            String notificationType) {
        this.notificationId = notificationId;
        this.title = title;
        this.message = message;
        this.sentDate = sentDate;
        this.notificationType = notificationType;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSentDate() {
        return sentDate;
    }

    public void setSentDate(String sentDate) {
        this.sentDate = sentDate;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }
}
