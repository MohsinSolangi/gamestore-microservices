package com.GameStore.ProductService.service;

import com.GameStore.ProductService.DTO.StockResponse;
import com.GameStore.ProductService.entity.Product;
import com.GameStore.ProductService.repo.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepo productRepo;

    @Cacheable("products")
    public List<Product> getAllProduct() {
        return productRepo.findAll();
    }

    @Cacheable(value = "product", key = "#id", unless = "#result == null")
    public Product getProductBydId(int id) {
        return productRepo.findById(id).orElse(null);
    }

    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "categories", allEntries = true),
            @CacheEvict(value = "search", allEntries = true)
    })
    public Product addProductOrUpdate(Product product, MultipartFile image) throws IOException {
        product.setImageName(image.getOriginalFilename());
        product.setImageType(image.getContentType());
        product.setImageData(image.getBytes());
        return productRepo.save(product);
    }

    @Caching(
            evict = {
                    @CacheEvict(value = "products", allEntries = true),
                    @CacheEvict(value = "categories", allEntries = true),
                    @CacheEvict(value = "search", allEntries = true)
            },
            put = @CachePut(value = "product", key = "#id")
    )

    @Transactional
    @CacheEvict(cacheNames = "product", key = "#id")
    public StockResponse updateStock(Integer id, int stock) {
        Product p = productRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        p.setStock(stock);
        p.setProductAvailable(stock > 0);
        return new StockResponse(p.getId(), p.getStock(), p.getProductAvailable());
    }

    public Product addProductOrUpdate(int id, Product product, MultipartFile image) throws IOException {
        Product existing = productRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        product.setStock(existing.getStock());
        existing.setName(product.getName());
        existing.setCompany(product.getCompany());
        existing.setPrice(product.getPrice());
        existing.setCategory(product.getCategory());
        existing.setDescription(product.getDescription());
        existing.setProductAvailable(product.getProductAvailable());

        if (image != null && !image.isEmpty()) {
            existing.setImageName(image.getOriginalFilename());
            existing.setImageType(image.getContentType());
            existing.setImageData(image.getBytes());
        }
        return productRepo.save(existing);
    }


    @Cacheable(value = "search", key = "#keyword")
    public List<Product> searchProduct(String keyword) {
        return productRepo.searchProduct(keyword);
    }

    @Cacheable("categories")
    public List<String> getCategories() {
        return productRepo.getCategories();
    }

    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "product", key = "#id"),
            @CacheEvict(value = "categories", allEntries = true),
            @CacheEvict(value = "search", allEntries = true)
    })
    public void deleteProduct(int id) {
        productRepo.deleteById(id);
    }
}