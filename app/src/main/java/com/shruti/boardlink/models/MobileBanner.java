
package com.shruti.boardlink.models;

public class MobileBanner {

    private String bannerId;
    private String title;
    private String description;
    private String imageUrl;
    private String targetUrl;
    private boolean isActive;

    public MobileBanner() {
    }

    public MobileBanner(String bannerId, String title,
                        String description, String imageUrl,
                        String targetUrl, boolean isActive) {
        this.bannerId = bannerId;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.targetUrl = targetUrl;
        this.isActive = isActive;
    }

    public String getBannerId() {
        return bannerId;
    }

    public void setBannerId(String bannerId) {
        this.bannerId = bannerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
