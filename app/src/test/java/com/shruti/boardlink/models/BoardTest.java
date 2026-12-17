
package com.shruti.boardlink.models;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BoardTest {

    @Test
    public void testBoardGettersAndSetters() {

        Board board = new Board();

        board.setBoardId("B101");
        board.setBoardName("ESP32");
        board.setBoardFamily("ESP");
        board.setDescription("ESP32 development board");
        board.setAvailabilityStatus("Available");

        assertEquals("B101", board.getBoardId());
        assertEquals("ESP32", board.getBoardName());
        assertEquals("ESP", board.getBoardFamily());
        assertEquals("ESP32 development board", board.getDescription());
        assertEquals("Available", board.getAvailabilityStatus());
    }
}
