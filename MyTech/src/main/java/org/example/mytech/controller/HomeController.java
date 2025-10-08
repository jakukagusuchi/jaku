package org.example.mytech.controller;

import org.example.mytech.service.PostService;
import org.example.mytech.service.SanPhamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PostService postService;
    private final SanPhamService sanPhamService;

    public HomeController(PostService postService, SanPhamService sanPhamService) {
        this.postService = postService;
        this.sanPhamService = sanPhamService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredPosts", postService.getAllPosts().subList(0, Math.min(3, postService.getAllPosts().size())));
        model.addAttribute("totalProducts", sanPhamService.getAllSanPham().size());
        model.addAttribute("totalPosts", postService.getAllPosts().size());
        return "home";
    }
}