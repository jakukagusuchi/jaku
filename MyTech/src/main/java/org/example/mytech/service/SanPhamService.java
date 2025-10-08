package org.example.mytech.service;

import org.example.mytech.model.SanPham;
import org.example.mytech.repository.SanPhamRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SanPhamService {

    private final SanPhamRepository sanPhamRepository;
    private PostService postService; // Inject sau để tránh circular dependency

    public SanPhamService(SanPhamRepository sanPhamRepository) {
        this.sanPhamRepository = sanPhamRepository;
    }

    // Setter injection để tránh circular dependency
    public void setPostService(PostService postService) {
        this.postService = postService;
    }

    public List<SanPham> getAllSanPham() {
        return sanPhamRepository.findAll();
    }

    public Optional<SanPham> getSanPhamById(String id) {
        return sanPhamRepository.findById(id);
    }

    public SanPham saveSanPham(SanPham sanPham) {
        return sanPhamRepository.save(sanPham);
    }

    public void deleteSanPham(String id) {
        sanPhamRepository.deleteById(id);
    }

    public List<SanPham> getSanPhamByBrand(String brand) {
        return sanPhamRepository.findByBrand(brand);
    }

    public List<String> getAllBrands() {
        return sanPhamRepository.findAll().stream()
                .map(SanPham::getProductBrand)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<SanPham> getSanPhamsByBrand(String brand) {
        return sanPhamRepository.findAll().stream()
                .filter(sp -> sp.getProductBrand().equalsIgnoreCase(brand))
                .collect(Collectors.toList());
    }

    // ✅ THÊM: Tính average rating từ tất cả posts của sản phẩm
    public Double getAverageRating(String sanPhamId) {
        if (postService == null) return null;

        var posts = postService.getPostsBySanPham(sanPhamId);
        if (posts.isEmpty()) return null;

        return posts.stream()
                .filter(post -> post.getRating() != null)
                .mapToInt(post -> post.getRating())
                .average()
                .orElse(0.0);
    }

    // ✅ THÊM: Đếm số lượng reviews
    public long getReviewCount(String sanPhamId) {
        if (postService == null) return 0;
        return postService.getPostsBySanPham(sanPhamId).size();
    }
}