package com.store.controller;

import com.store.service.ProductService;
import com.store.payload.ProductDTO;
import com.store.payload.ProductRequest;
import com.store.payload.QuantityRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        List<ProductDTO> products = productService.getAllProducts();
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        ProductDTO productDTO = productService.getProductById(id);
        return new ResponseEntity<>(productDTO, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductRequest productRequest) {
        ProductDTO savedProduct = productService.createProduct(productRequest);
        return ResponseEntity.created(URI.create("/api/products/" + savedProduct.getId())).body(savedProduct);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(@Valid @RequestBody ProductRequest productRequest,
                                                    @PathVariable Long id) {
        ProductDTO updatedProduct = productService.updateProduct(id, productRequest);
        return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/{id}/sell")
    public ResponseEntity<ProductDTO> sellProduct(@PathVariable Long id,
                                                  @Valid @RequestBody QuantityRequest quantityRequest) {
        ProductDTO productDTO = productService.sellProduct(id, quantityRequest.getQuantity());
        return new ResponseEntity<>(productDTO, HttpStatus.OK);
    }

    @PostMapping("/{id}/restock")
    public ResponseEntity<ProductDTO> restockProduct(@PathVariable Long id,
                                                     @Valid @RequestBody QuantityRequest quantityRequest) {
        ProductDTO productDTO = productService.restockProduct(id, quantityRequest.getQuantity());
        return new ResponseEntity<>(productDTO, HttpStatus.OK);
    }
}
