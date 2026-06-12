package com.ssafy.petcarebox.dto;

public class CommentCreateRequest {
    private String userId;
    private double rating;
    private String comment;

    public CommentCreateRequest() {}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}