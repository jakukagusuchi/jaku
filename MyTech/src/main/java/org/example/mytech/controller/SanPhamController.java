package org.example.mytech.controller;

import org.example.mytech.model.Post;
import org.example.mytech.model.SanPham;
import org.example.mytech.service.PostService;
import org.example.mytech.service.SanPhamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/product")
public class SanPhamController {

    private final SanPhamService sanPhamService;
    private final PostService postService;

    public SanPhamController(SanPhamService sanPhamService, PostService postService) {
        this.sanPhamService = sanPhamService;
        this.postService = postService;

        // ✅ Setup circular dependency
        sanPhamService.setPostService(postService);
    }

    // ✅ UPDATED: Thêm brand filter
    @GetMapping
    public String getAllSanPham(@RequestParam(required = false, defaultValue = "all") String brand,
                                Model model) {
        List<SanPham> sanPhams;

        if ("all".equals(brand)) {
            sanPhams = sanPhamService.getAllSanPham();
        } else {
            sanPhams = sanPhamService.getSanPhamsByBrand(brand);
        }

        model.addAttribute("sanPhams", sanPhams);
        model.addAttribute("brands", sanPhamService.getAllBrands());
        model.addAttribute("selectedBrand", brand);

        return "product/list";
    }

    @GetMapping("/{id}")
    public String getSanPhamDetail(@PathVariable String id, Model model) {
        var sanPham = sanPhamService.getSanPhamById(id);
        if (sanPham.isPresent()) {
            model.addAttribute("sanPham", sanPham.get());

            List<Post> posts = postService.getPostsBySanPham(id);
            model.addAttribute("posts", posts);

            // ✅ THÊM: Tính average rating và review count
            Double avgRating = sanPhamService.getAverageRating(id);
            long reviewCount = sanPhamService.getReviewCount(id);

            model.addAttribute("averageRating", avgRating);
            model.addAttribute("reviewCount", reviewCount);

            return "product/detail";
        }
        return "redirect:/product";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("sanPham", new SanPham());
        return "product/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        var sanPham = sanPhamService.getSanPhamById(id);
        if (sanPham.isPresent()) {
            model.addAttribute("sanPham", sanPham.get());
            return "product/form";
        }
        return "redirect:/product";
    }

    @PostMapping("/save")
    public String saveSanPham(@ModelAttribute SanPham sanPham) {
        sanPhamService.saveSanPham(sanPham);
        return "redirect:/product";
    }

    @GetMapping("/delete/{id}")
    public String deleteSanPham(@PathVariable String id) {
        sanPhamService.deleteSanPham(id);
        return "redirect:/product";
    }
}