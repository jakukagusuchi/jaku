package org.example.mytech.service;

import org.example.mytech.model.Post;
import org.example.mytech.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentService commentService;
    private final SanPhamService sanPhamService;

    public PostService(PostRepository postRepository, CommentService commentService,
                       SanPhamService sanPhamService) {
        this.postRepository = postRepository;
        this.commentService = commentService;
        this.sanPhamService = sanPhamService;
    }

    // ✅ THÊM: Lấy posts theo brand
    public List<Post> getPostsByBrand(String brand) {
        if (brand == null || brand.isEmpty() || "all".equals(brand)) {
            return getAllPosts();
        }
        return postRepository.findAll().stream()
                .filter(post -> post.getSanPham() != null &&
                        post.getSanPham().getProductBrand().equalsIgnoreCase(brand))
                .collect(Collectors.toList());
    }

    // ✅ THÊM: Lấy brands từ posts (đảm bảo chỉ hiển thị brands có bài viết)
    public List<String> getBrandsFromPosts() {
        return postRepository.findAll().stream()
                .filter(post -> post.getSanPham() != null)
                .map(post -> post.getSanPham().getProductBrand())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // Các method cũ giữ nguyên...
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    public Optional<Post> getPostById(String id) {
        return postRepository.findById(id);
    }

    public Post savePost(Post post) {
        return postRepository.save(post);
    }

    public void deletePost(String id) {
        commentService.deleteCommentsByPostId(id);
        postRepository.deleteById(id);
    }

    public List<Post> getPostsBySanPham(String sanPhamId) {
        return postRepository.findBySanPhamId(sanPhamId);
    }

    public long getCommentCount(String postId) {
        return commentService.countCommentsByPostId(postId);
    }
}