package org.example.mytech.repository;

import org.example.mytech.model.Post;
import org.example.mytech.model.SanPham;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PostRepository {

    private final Map<String, Post> postStore = new ConcurrentHashMap<>();
    private long idCounter = 5;

    public PostRepository() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        List<SanPham> sanPhams = Arrays.asList(
                new SanPham("SP001", "iPhone 15 Pro Max", "Apple",
                        "Flagship smartphone với chip A17 Pro và camera 48MP",
                        "https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/i/p/iphone-15-pro-max_3.png",
                        29990000.0),
                new SanPham("SP002", "Samsung Galaxy S24 Ultra", "Samsung",
                        "Điện thoại cao cấp với bút S-Pen và camera siêu zoom",
                        "https://images.samsung.com/is/image/samsung/p6pim/vn/2401/gallery/vn-galaxy-s24-s928-sm-s928bzgfxxv-539117819",
                        24990000.0),
                new SanPham("SP003", "MacBook Air M3", "Apple",
                        "Laptop siêu mỏng nhẹ với chip Apple M3",
                        "https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/mba13-midnight-select-202402?wid=904&hei=840&fmt=jpeg&qlt=90&.v=1708367461934",
                        32990000.0),
                new SanPham("SP005", "Sony WH-1000XM5", "Sony",
                        "Tai nghe chống ồn tốt nhất thị trường",
                        "https://songlongmedia.com/media/product/3574_tai_nghe_sony_wh_1000xm5_like_new_99_songlongmedia__1_.jpg",
                        7990000.0)
        );

        // ✅ Tạo bài viết với rating
        List<Post> samplePosts = Arrays.asList(
                new Post("P001",
                        "Đánh giá iPhone 15 Pro Max: Flagship đáng mua nhất 2024?",
                        "iPhone 15 Pro Max tiếp tục khẳng định vị thế của Apple trong thế giới smartphone cao cấp...",
                        "https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/i/p/iphone-15-pro-max_3.png",
                        createDate(2024, 0, 15),
                        "Tech Reviewer",
                        sanPhams.get(0),
                        5), // ✅ Rating: 5 sao

                new Post("P002",
                        "Samsung Galaxy S24 Ultra: Trải nghiệm bút S-Pen đỉnh cao",
                        "Galaxy S24 Ultra mang đến những cải tiến đáng giá với bút S-Pen và camera siêu zoom...",
                        "data:image/jpeg;base64,/9j/4AAQSkZJRg...",
                        createDate(2024, 0, 20),
                        "Mobile Expert",
                        sanPhams.get(1),
                        4), // ✅ Rating: 4 sao

                new Post("P003",
                        "MacBook Air M3: Laptop hoàn hảo cho dân văn phòng",
                        "MacBook Air M3 tiếp tục duy trì sự cân bằng hoàn hảo giữa hiệu năng và thiết kế...",
                        "https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/mba13-midnight-select-202402?wid=904&hei=840&fmt=jpeg&qlt=90&.v=1708367461934",
                        createDate(2024, 0, 25),
                        "Laptop Enthusiast",
                        sanPhams.get(2),
                        5), // ✅ Rating: 5 sao

                new Post("P004",
                        "Sony WH-1000XM5: Tai nghe chống ồn đỉnh cao",
                        "Sony WH-1000XM5 tiếp tục khẳng định vị thế dẫn đầu trong phân khúc tai nghe chống ồn...",
                        "https://songlongmedia.com/media/product/3574_tai_nghe_sony_wh_1000xm5_like_new_99_songlongmedia__1_.jpg",
                        createDate(2024, 0, 30),
                        "Audio Expert",
                        sanPhams.get(3),
                        4) // ✅ Rating: 4 sao
        );

        for (Post post : samplePosts) {
            postStore.put(post.getPostId(), post);
        }
    }

    private Date createDate(int year, int month, int day) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, 10, 0, 0);
        return calendar.getTime();
    }

    public List<Post> findAll() {
        return new ArrayList<>(postStore.values());
    }

    public Optional<Post> findById(String id) {
        return Optional.ofNullable(postStore.get(id));
    }

    public Post save(Post post) {
        if (post.getPostId() == null) {
            String newId = "P" + String.format("%03d", idCounter++);
            post.setPostId(newId);
        }
        postStore.put(post.getPostId(), post);
        return post;
    }

    public void deleteById(String id) {
        postStore.remove(id);
    }

    public List<Post> findBySanPhamId(String sanPhamId) {
        return postStore.values().stream()
                .filter(post -> post.getSanPham() != null &&
                        post.getSanPham().getProductId().equals(sanPhamId))
                .toList();
    }
}