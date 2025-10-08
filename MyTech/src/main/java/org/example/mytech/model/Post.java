package org.example.mytech.model;

import java.util.Date;

public class Post {
    private String postId;
    private String postName;
    private String postContent;
    private String postImage;
    private Date postDate;
    private String postAuthor;
    private SanPham sanPham;
    private Integer rating; // Đánh giá từ 1-5 sao

    public Post() {
        this.postDate = new Date();
        this.rating = 5; // Default 5 sao
    }

    // Constructor đầy đủ
    public Post(String postId, String postName, String postContent, String postImage,
                Date postDate, String postAuthor, SanPham sanPham, Integer rating) {
        this.postId = postId;
        this.postName = postName;
        this.postContent = postContent;
        this.postImage = postImage;
        this.postDate = postDate;
        this.postAuthor = postAuthor;
        this.sanPham = sanPham;
        this.rating = rating;
    }

    // Getters and Setters
    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getPostName() {
        return postName;
    }

    public void setPostName(String postName) {
        this.postName = postName;
    }

    public String getPostContent() {
        return postContent;
    }

    public void setPostContent(String postContent) {
        this.postContent = postContent;
    }

    public String getPostImage() {
        return postImage;
    }

    public void setPostImage(String postImage) {
        this.postImage = postImage;
    }

    public Date getPostDate() {
        return postDate;
    }

    public void setPostDate(Date postDate) {
        this.postDate = postDate;
    }

    public String getPostAuthor() {
        return postAuthor;
    }

    public void setPostAuthor(String postAuthor) {
        this.postAuthor = postAuthor;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        // Validate rating trong khoảng 1-5
        if (rating != null && rating >= 1 && rating <= 5) {
            this.rating = rating;
        } else if (rating == null) {
            this.rating = 5; // Default
        }
    }
}