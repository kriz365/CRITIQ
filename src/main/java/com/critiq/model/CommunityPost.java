package com.critiq.model;

import java.sql.Timestamp;

public class CommunityPost {
    private int communityPostId;
    private int communityId;
    private int userId;
    private String username;
    private String communityName;
    private String content;
    private Timestamp createdAt;

    public int getCommunityPostId() {
        return communityPostId;
    }

    public void setCommunityPostId(int communityPostId) {
        this.communityPostId = communityPostId;
    }

    public int getCommunityId() {
        return communityId;
    }

    public void setCommunityId(int communityId) {
        this.communityId = communityId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCommunityName() {
        return communityName;
    }

    public void setCommunityName(String communityName) {
        this.communityName = communityName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
