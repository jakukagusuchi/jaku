package org.example.mytech.repository;

import org.example.mytech.model.SanPham;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SanPhamRepository {

    private final Map<String, SanPham> sanPhamStore = new ConcurrentHashMap<>();
    private long idCounter = 6; // Bắt đầu từ 6 vì đã có 5 sản phẩm mẫu

    public SanPhamRepository() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        // Dữ liệu sản phẩm cố định
        List<SanPham> sampleSanPhams = Arrays.asList(
                new SanPham("SP001", "iPhone 15 Pro Max", "Apple",
                        "Flagship smartphone với chip A17 Pro và camera 48MP",
                        "https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/i/p/iphone-15-pro-max_3.png",
                        29990000.0),

                new SanPham("SP002", "Samsung Galaxy S24 Ultra", "Samsung",
                        "Điện thoại cao cấp với bút S-Pen và camera siêu zoom",
                        "data:image/jpeg;base64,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",
                        24990000.0),

                new SanPham("SP003", "MacBook Air M3", "Apple",
                        "Laptop siêu mỏng nhẹ với chip Apple M3",
                        "https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/mba13-midnight-select-202402?wid=904&hei=840&fmt=jpeg&qlt=90&.v=1708367461934",
                        32990000.0),

                new SanPham("SP004", "Dell XPS 13", "Dell",
                        "Laptop cao cấp với màn hình viền cực mỏng",
                        "https://i.dell.com/is/image/DellContent/content/dam/ss2/product-images/dell-client-products/notebooks/xps-notebooks/xps-13-9315/media-gallery/notebook-xps-9315-nt-blue-gallery-3.psd?fmt=pjpg&pscan=auto&scl=1&wid=3337&hei=2417&qlt=100,0&resMode=sharp2&size=3337,2417&chrss=full",
                        25990000.0),

                new SanPham("SP005", "Sony WH-1000XM5", "Sony",
                        "Tai nghe chống ồn tốt nhất thị trường",
                        "https://songlongmedia.com/media/product/3574_tai_nghe_sony_wh_1000xm5_like_new_99_songlongmedia__1_.jpg",
                        7990000.0)
        );

        for (SanPham sp : sampleSanPhams) {
            sanPhamStore.put(sp.getProductId(), sp);
        }
    }

    // CRUD methods
    public List<SanPham> findAll() {
        return new ArrayList<>(sanPhamStore.values());
    }

    public Optional<SanPham> findById(String id) {
        return Optional.ofNullable(sanPhamStore.get(id));
    }

    public SanPham save(SanPham sanPham) {
        if (sanPham.getProductId() == null) {
            String newId = "SP" + String.format("%03d", idCounter++);
            sanPham.setProductId(newId);
        }
        sanPhamStore.put(sanPham.getProductId(), sanPham);
        return sanPham;
    }

    public void deleteById(String id) {
        sanPhamStore.remove(id);
    }

    public List<SanPham> findByBrand(String brand) {
        return sanPhamStore.values().stream()
                .filter(sp -> sp.getProductBrand().equalsIgnoreCase(brand))
                .toList();
    }
}