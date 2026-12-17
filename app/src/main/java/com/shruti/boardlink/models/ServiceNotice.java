
package com.shruti.boardlink.models;

public class ServiceNotice {

    private String noticeId;
    private String title;
    private String message;
    private String noticeDate;
    private String noticeType;

    public ServiceNotice() {
    }

    public ServiceNotice(String noticeId, String title,
                         String message, String noticeDate,
                         String noticeType) {
        this.noticeId = noticeId;
        this.title = title;
        this.message = message;
        this.noticeDate = noticeDate;
        this.noticeType = noticeType;
    }

    public String getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(String noticeId) {
        this.noticeId = noticeId;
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

    public String getNoticeDate() {
        return noticeDate;
    }

    public void setNoticeDate(String noticeDate) {
        this.noticeDate = noticeDate;
    }

    public String getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(String noticeType) {
        this.noticeType = noticeType;
    }
}
