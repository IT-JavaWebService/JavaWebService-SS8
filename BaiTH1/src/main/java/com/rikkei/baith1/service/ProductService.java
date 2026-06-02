package com.rikkei.baith1.service;

import com.rikkei.baith1.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public void stockIn(String sku, Integer quantity, String username, String role) {
        int rowsAffected = productRepository.stockIn(sku, quantity);
        if(rowsAffected == 0) {
            throw new RuntimeException("Khong tim thay san pham co SKU: " + sku);
        }
    }

    @Transactional
    public void stockOut(String sku, Integer quantity, String username, String role) {
        productRepository.findBySku(sku). orElseThrow(()-> new RuntimeException("Khong tim thay san pham co SKU: " + sku));

        int rowsAffected = productRepository.stockOut(sku, quantity);
        if (rowsAffected == 0) {
            throw new RuntimeException("Xuất kho thất bại: Số lượng xuất vượt quá tồn kho hiện có!");
        }
    }

    @Transactional
    public String inspectInventory() {
        try {
            Thread.sleep(200);
        }catch(InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "Kiem ke hoan tat: Tong so luong hang hoa on dinh";
    }

    @Transactional
    public void deleteProduct(Long id, String username, String role) {
        productRepository.deleteById(id);
    }
}
