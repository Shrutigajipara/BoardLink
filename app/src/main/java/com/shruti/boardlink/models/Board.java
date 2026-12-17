
package com.shruti.boardlink.models;

public class Board {

    private String boardId;
    private String boardName;
    private String boardFamily;
    private String description;
    private String availabilityStatus;

    // Empty constructor
    public Board() {
    }

    // Parameterized constructor
    public Board(String boardId, String boardName,
                 String boardFamily, String description,
                 String availabilityStatus) {

        this.boardId = boardId;
        this.boardName = boardName;
        this.boardFamily = boardFamily;
        this.description = description;
        this.availabilityStatus = availabilityStatus;
    }

    // Getters and Setters
    public String getBoardId() {
        return boardId;
    }

    public void setBoardId(String boardId) {
        this.boardId = boardId;
    }

    public String getBoardName() {
        return boardName;
    }

    public void setBoardName(String boardName) {
        this.boardName = boardName;
    }

    public String getBoardFamily() {
        return boardFamily;
    }

    public void setBoardFamily(String boardFamily) {
        this.boardFamily = boardFamily;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }
}
