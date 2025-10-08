package org.example.mytech.controller;

import org.example.mytech.model.Comment;
import org.example.mytech.model.Post;
import org.example.mytech.model.SanPham;
import org.example.mytech.service.CommentService;
import org.example.mytech.service.PostService;
import org.example.mytech.service.SanPhamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;
    private final SanPhamService sanPhamService;
    private final CommentService commentService;

    public PostController(PostService postService, SanPhamService sanPhamService,
                          CommentService commentService) {
        this.postService = postService;
        this.sanPhamService = sanPhamService;
        this.commentService = commentService;
    }

    // ✅ UPDATED: Thêm brand filter cho posts
    @GetMapping
    public String getAllPosts(@RequestParam(required = false, defaultValue = "all") String brand,
                              Model model) {
        List<Post> posts;

        if ("all".equals(brand)) {
            posts = postService.getAllPosts();
        } else {
            posts = postService.getPostsByBrand(brand);
        }

        model.addAttribute("posts", posts);
        model.addAttribute("brands", sanPhamService.getAllBrands());
        model.addAttribute("selectedBrand", brand);

        return "post/list";
    }

    @GetMapping("/{id}")
    public String getPostDetail(@PathVariable String id, Model model) {
        var post = postService.getPostById(id);
        if (post.isPresent()) {
            model.addAttribute("post", post.get());

            // Lấy comments theo cấu trúc cây
            var comments = commentService.getCommentsByPostId(id);
            model.addAttribute("comments", comments);
            model.addAttribute("totalComments", commentService.countCommentsByPostId(id));

            // Tạo comment form mới
            model.addAttribute("newComment", new Comment());

            return "post/detail";
        }
        return "redirect:/posts";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("post", new Post());
        // ✅ THAY ĐỔI: Truyền danh sách brands thay vì tất cả sản phẩm
        model.addAttribute("brands", sanPhamService.getAllBrands());
        return "post/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        var post = postService.getPostById(id);
        if (post.isPresent()) {
            model.addAttribute("post", post.get());
            // ✅ THAY ĐỔI: Truyền danh sách brands
            model.addAttribute("brands", sanPhamService.getAllBrands());
            return "post/form";
        }
        return "redirect:/posts";
    }

    // ✅ THÊM ENDPOINT MỚI: API để lấy sản phẩm theo brand (AJAX)
    @GetMapping("/api/products-by-brand")
    @ResponseBody
    public List<SanPham> getProductsByBrand(@RequestParam String brand) {
        return sanPhamService.getSanPhamsByBrand(brand);
    }

    @PostMapping("/save")
    public String savePost(@ModelAttribute Post post,
                           @RequestParam String sanPhamId,
                           @RequestParam(defaultValue = "5") Integer rating) {
        var sanPham = sanPhamService.getSanPhamById(sanPhamId);
        if (sanPham.isPresent()) {
            post.setSanPham(sanPham.get());
        }
        post.setPostDate(new Date());
        post.setRating(rating); // ✅ Set rating
        postService.savePost(post);
        return "redirect:/posts";
    }

    @GetMapping("/delete/{id}")
    public String deletePost(@PathVariable String id) {
        // Xóa tất cả comments của post trước
        commentService.deleteCommentsByPostId(id);
        // Sau đó xóa post
        postService.deletePost(id);
        return "redirect:/posts";
    }

    // ========== COMMENT ENDPOINTS ==========

    @PostMapping("/{postId}/comments")
    public String addComment(@PathVariable String postId,
                             @RequestParam String content,
                             @RequestParam String author,
                             @RequestParam(required = false) String parentCommentId,
                             RedirectAttributes redirectAttributes) {

        if (content == null || content.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Nội dung comment không được để trống");
            return "redirect:/posts/" + postId;
        }

        if (author == null || author.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng nhập tên của bạn");
            return "redirect:/posts/" + postId;
        }

        Comment comment = new Comment();
        comment.setContent(content.trim());
        comment.setAuthor(author.trim());
        comment.setPostId(postId);
        comment.setParentCommentId(parentCommentId);

        commentService.saveComment(comment);

        redirectAttributes.addFlashAttribute("success", "Đã thêm bình luận thành công!");
        return "redirect:/posts/" + postId + "#comment-section";
    }

    @GetMapping("/{postId}/comments/{commentId}/delete")
    public String deleteComment(@PathVariable String postId,
                                @PathVariable String commentId,
                                RedirectAttributes redirectAttributes) {
        commentService.deleteComment(commentId);
        redirectAttributes.addFlashAttribute("success", "Đã xóa bình luận!");
        return "redirect:/posts/" + postId + "#comment-section";
    }
}