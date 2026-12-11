package com.example.devplanner.DTO;

public class GoalRequestDTO {
    private String title;
    private String description;
    private String statu;
    private Long userId;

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

    public String getStatus() {
        return statu;
    }

    public void setStatus(String statu) {
        this.statu = statu;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
