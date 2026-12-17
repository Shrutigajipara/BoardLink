package com.shruti.boardlink.models;

public class Reservation {

    private String reservationId;
    private String boardId;
    private  String boardName;
    private String requestStatus;
    private String requestDate;

    public Reservation() {

    }
    public Reservation (String reservationId, String boardId, String boardName,
                        String requestStatus, String requestDate){
        this.reservationId = reservationId;
        this.boardId = boardId;
        this.boardName = boardName;
        this.requestStatus = requestStatus;
        this.requestDate = requestDate;
    }

    public String getReservationId() {
        return reservationId;
    }
    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public  String getBoardId() {
        return  boardId;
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

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }
}
