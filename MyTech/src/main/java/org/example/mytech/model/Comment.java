package org.example.mytech.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Comment {
    private String commentId;
    private String content;
    private String author;
    private Date createdDate;
    private String postId;

    // Self-referencing cho nested comments
    private String parentCommentId; // null nếu là comment gốc
    private List<Comment> replies; // Danh sách reply

    public Comment() {
        this.createdDate = new Date();
        this.replies = new ArrayList<>();
    }

    public Comment(String commentId, String content, String author,
                   String postId, String parentCommentId) {
        this.commentId = commentId;
        this.content = content;
        this.author = author;
        this.postId = postId;
        this.parentCommentId = parentCommentId;
        this.createdDate = new Date();
        this.replies = new ArrayList<>();
    }

    // Getters and Setters
    public String getCommentId() { return commentId; }
    public void setCommentId(String commentId) { this.commentId = commentId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }

    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }

    public String getParentCommentId() { return parentCommentId; }
    public void setParentCommentId(String parentCommentId) {
        this.parentCommentId = parentCommentId;
    }

    public List<Comment> getReplies() { return replies; }
    public void setReplies(List<Comment> replies) { this.replies = replies; }

    public void addReply(Comment reply) {
        this.replies.add(reply);
    }

    // Helper method
    public boolean isRootComment() {
        return parentCommentId == null;
    }

    public int getReplyCount() {
        int count = replies.size();
        for (Comment reply : replies) {
            count += reply.getReplyCount();
        }
        return count;
    }
}