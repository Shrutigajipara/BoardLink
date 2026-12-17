
package com.shruti.boardlink.models;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ReservationTest {

    @Test
    public void testReservationGettersAndSetters() {

        Reservation reservation = new Reservation();

        reservation.setReservationId("R101");
        reservation.setBoardId("B101");
        reservation.setBoardName("ESP32");
        reservation.setRequestStatus("Pending");
        reservation.setRequestDate("17-12-2026");

        assertEquals("R101", reservation.getReservationId());
        assertEquals("B101", reservation.getBoardId());
        assertEquals("ESP32", reservation.getBoardName());
        assertEquals("Pending", reservation.getRequestStatus());
        assertEquals("17-12-2026", reservation.getRequestDate());
    }
}
