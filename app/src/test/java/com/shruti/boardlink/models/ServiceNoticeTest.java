
package com.shruti.boardlink.models;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ServiceNoticeTest {

    @Test
    public void testServiceNoticeGettersAndSetters() {

        ServiceNotice notice = new ServiceNotice();

        notice.setNoticeId("N101");
        notice.setTitle("Maintenance Notice");
        notice.setMessage("Scheduled maintenance tomorrow");
        notice.setNoticeDate("17-12-2026");
        notice.setNoticeType("Maintenance");

        assertEquals("N101", notice.getNoticeId());
        assertEquals("Maintenance Notice", notice.getTitle());
        assertEquals("Scheduled maintenance tomorrow", notice.getMessage());
        assertEquals("17-12-2026", notice.getNoticeDate());
        assertEquals("Maintenance", notice.getNoticeType());
    }
}
