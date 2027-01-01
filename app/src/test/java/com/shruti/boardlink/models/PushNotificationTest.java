
package com.shruti.boardlink.models;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PushNotificationTest {

    @Test
    public void testPushNotificationGettersAndSetters() {

        PushNotification notification = new PushNotification();

        notification.setNotificationId("P101");
        notification.setTitle("Service Update");
        notification.setMessage("New boards are available");
        notification.setSentDate("17-12-2026");
        notification.setNotificationType("Service");

        assertEquals("P101", notification.getNotificationId());
        assertEquals("Service Update", notification.getTitle());
        assertEquals("New boards are available", notification.getMessage());
        assertEquals("17-12-2026", notification.getSentDate());
        assertEquals("Service", notification.getNotificationType());
    }
}
