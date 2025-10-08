package org.example.mytech.repository;

import org.example.mytech.model.Comment;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class CommentRepository {

    private final Map<String, Comment> commentStore = new ConcurrentHashMap<>();
    private long idCounter = 1;

    public CommentRepository() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        // Sample comments cho bài viết P001
        Comment c1 = new Comment("C001", "Đánh giá rất chi tiết! Cảm ơn tác giả đã chia sẻ.",
                "Nguyễn Văn A", "P001", null);
        c1.setCreatedDate(createDate(2024, 0, 16, 10, 30));

        Comment c2 = new Comment("C002", "Mình cũng đang dùng iPhone 15 Pro Max, camera thực sự ấn tượng!",
                "Trần Thị B", "P001", null);
        c2.setCreatedDate(createDate(2024, 0, 16, 14, 20));

        Comment c3 = new Comment("C003", "Bạn thấy pin của máy thế nào?",
                "Lê Văn C", "P001", "C002");
        c3.setCreatedDate(createDate(2024, 0, 16, 15, 10));

        Comment c4 = new Comment("C004", "Pin dùng được cả ngày nếu không chơi game nặng. Khá ổn!",
                "Trần Thị B", "P001", "C003");
        c4.setCreatedDate(createDate(2024, 0, 16, 16, 0));

        Comment c5 = new Comment("C005", "Cảm ơn bạn nhiều! Mình sẽ cân nhắc mua.",
                "Lê Văn C", "P001", "C004");
        c5.setCreatedDate(createDate(2024, 0, 16, 16, 30));

        // Sample comments cho bài viết P002
        Comment c6 = new Comment("C006", "Samsung S24 Ultra có hỗ trợ AI tốt không?",
                "Phạm Văn D", "P002", null);
        c6.setCreatedDate(createDate(2024, 0, 21, 9, 0));

        commentStore.put("C001", c1);
        commentStore.put("C002", c2);
        commentStore.put("C003", c3);
        commentStore.put("C004", c4);
        commentStore.put("C005", c5);
        commentStore.put("C006", c6);

        idCounter = 7;
    }

    private Date createDate(int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, hour, minute, 0);
        return calendar.getTime();
    }

    // Lấy tất cả comments của một post (đã build tree structure)
    public List<Comment> findByPostId(String postId) {
        Map<String, Comment> allComments = commentStore.values().stream()
                .filter(c -> c.getPostId().equals(postId))
                .collect(Collectors.toMap(Comment::getCommentId, c -> c));

        // Build tree structure
        List<Comment> rootComments = new ArrayList<>();

        for (Comment comment : allComments.values()) {
            if (comment.isRootComment()) {
                // Reset replies để tránh duplicate khi reload
                comment.setReplies(new ArrayList<>());
                rootComments.add(comment);
            }
        }

        // Attach replies to parents
        for (Comment comment : allComments.values()) {
            if (!comment.isRootComment()) {
                Comment parent = allComments.get(comment.getParentCommentId());
                if (parent != null) {
                    parent.addReply(comment);
                }
            }
        }

        // Sort by date
        rootComments.sort((a, b) -> b.getCreatedDate().compareTo(a.getCreatedDate()));

        return rootComments;
    }

    // Lưu comment mới
    public Comment save(Comment comment) {
        if (comment.getCommentId() == null || comment.getCommentId().isEmpty()) {
            String newId = "C" + String.format("%03d", idCounter++);
            comment.setCommentId(newId);
        }
        comment.setCreatedDate(new Date());
        commentStore.put(comment.getCommentId(), comment);
        return comment;
    }

    // Xóa comment (và tất cả replies)
    public void deleteById(String commentId) {
        Comment comment = commentStore.get(commentId);
        if (comment != null) {
            // Xóa tất cả replies recursively
            deleteRepliesRecursive(commentId);
            commentStore.remove(commentId);
        }
    }

    private void deleteRepliesRecursive(String parentId) {
        List<Comment> replies = commentStore.values().stream()
                .filter(c -> parentId.equals(c.getParentCommentId()))
                .collect(Collectors.toList());

        for (Comment reply : replies) {
            deleteRepliesRecursive(reply.getCommentId());
            commentStore.remove(reply.getCommentId());
        }
    }

    // Xóa tất cả comments của một post
    public void deleteByPostId(String postId) {
        List<String> commentIds = commentStore.values().stream()
                .filter(c -> c.getPostId().equals(postId))
                .map(Comment::getCommentId)
                .collect(Collectors.toList());

        commentIds.forEach(commentStore::remove);
    }

    // Đếm số comment của post (bao gồm replies)
    public long countByPostId(String postId) {
        return commentStore.values().stream()
                .filter(c -> c.getPostId().equals(postId))
                .count();
    }

    // Tìm comment theo ID
    public Optional<Comment> findById(String commentId) {
        return Optional.ofNullable(commentStore.get(commentId));
    }
}