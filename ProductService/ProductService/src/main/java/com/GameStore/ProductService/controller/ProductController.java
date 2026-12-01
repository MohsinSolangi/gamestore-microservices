package com.GameStore.ProductService.controller;

import com.GameStore.ProductService.DTO.ProductSummary;
import com.GameStore.ProductService.DTO.StockRequest;
import com.GameStore.ProductService.DTO.StockResponse;
import com.GameStore.ProductService.service.ProductService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.GameStore.ProductService.entity.Product;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api")
public class ProductController {


    @Value("${server.port}")
    private String port;

    protected final ObjectMapper objectMapper;
    private ProductService productService;

    public ProductController(ProductService productService, ObjectMapper objectMapper) {
        this.productService = productService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/product")
    public ResponseEntity<?> addproduct(
            @RequestPart("product") String productJson,
            @RequestPart("imageFile") MultipartFile imageFile) throws IOException {
        Product product;

        try {
            product = objectMapper.readValue(productJson, Product.class);

        } catch (Exception e) {
            System.out.println("error adding product =====>"+e.getMessage());
            return ResponseEntity.badRequest().body("Invalid product JSON: " + e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.addProductOrUpdate(product, imageFile));
    }

    @PutMapping("/product/{id}/stock")
    public ResponseEntity<StockResponse> updateStock(@PathVariable Integer id, @Valid @RequestBody StockRequest req) {
        log.info("stock id =="+id+"req----------->"+req.toString());
        return ResponseEntity.ok(productService.updateStock(id, req.stock()));
    }


    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts(){

        log.info("get all products port"+port);

        return new ResponseEntity<>(productService.getAllProduct(), HttpStatus.OK);
    }

    @GetMapping("/product/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable int id){
        Product product  = productService.getProductBydId(id);

        if(product !=null){
            return new ResponseEntity<>(product,HttpStatus.OK);
        }else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @GetMapping("/product/{id}/summary")
    public ResponseEntity<ProductSummary> getSummary(@PathVariable Integer id) {
        Product p = productService.getProductBydId(id);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new ProductSummary(p.getId(), p.getName(), p.getPrice(), p.getProductAvailable()));
    }

    @GetMapping("product/{productId}/image")
    public ResponseEntity<byte[]> getImageByProductId(@PathVariable int productId){

        Product product =productService.getProductBydId(productId);

        if(product !=null){
            return new ResponseEntity<>(product.getImageData(),HttpStatus.OK);
        }else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

    }

    @PutMapping("/product/{id}")
    public ResponseEntity<String> UpdateProduct(@PathVariable int id, @RequestPart Product product, @RequestPart MultipartFile imageFile){

        try {
             productService.addProductOrUpdate( id, product,imageFile);

            return new ResponseEntity<>("updated", HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }


    @DeleteMapping("/product/{id}")
    public ResponseEntity<String> deleteproduct(@PathVariable int id){
        Product product =productService.getProductBydId(id);
        if(product !=null) {
            productService.deleteProduct(id);
            return new ResponseEntity<>("Deleted", HttpStatus.OK);
        }else {
            return new ResponseEntity<>( HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/products/search")
    public ResponseEntity<List<Product>>  searchProduct(@RequestParam String keyword){

        List<Product> products = productService.searchProduct(keyword);

        System.out.println("search keyword"+keyword);

        return  new ResponseEntity<>(products,HttpStatus.OK);

    }

    @GetMapping("/product/categories")
    public ResponseEntity<List<String>> getCategory(){

        try {
            List<String> categories = productService.getCategories();
            System.out.println("categories"+categories);
            return new ResponseEntity<>( categories, HttpStatus.ACCEPTED);
        } catch ( Exception e) {
            System.out.println("error message"+e.getMessage());
            // Log the exception for debugging
            e.printStackTrace();
            // Return an error response with HTTP 500 status
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        }
    }

}
