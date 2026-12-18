
package com.store.service;

import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.exception.APIException;
import com.store.exception.ResourceNotFoundException;
import com.store.model.Category;
import com.store.model.Product;
import com.store.model.Supplier;
import com.store.payload.ProductDTO;
import com.store.payload.ProductRequest;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository,
                          ModelMapper modelMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.modelMapper = modelMapper;
    }

    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(product -> {
                    ProductDTO productDTO =
                            modelMapper.map(product, ProductDTO.class);

                    productDTO.setCategoryId(product.getCategory().getId());
                    productDTO.setCategoryName(product.getCategory().getName());
                    productDTO.setSupplierId(product.getSupplier().getId());
                    productDTO.setSupplierName(product.getSupplier().getName());

                    return productDTO;
                })
                .toList();
    }

    public ProductDTO getProductById(Long id) {
        Product product = getProduct(id);

        ProductDTO productDTO =
                modelMapper.map(product, ProductDTO.class);

        productDTO.setCategoryId(product.getCategory().getId());
        productDTO.setCategoryName(product.getCategory().getName());
        productDTO.setSupplierId(product.getSupplier().getId());
        productDTO.setSupplierName(product.getSupplier().getName());

        return productDTO;
    }

    public ProductDTO createProduct(ProductRequest productRequest) {
        if (productRepository.existsByNameIgnoreCase(productRequest.getName())) {
            throw new APIException(
                    "a product named '" + productRequest.getName() + "' already exists");
        }

        Category category = getCategory(productRequest.getCategoryId());
        Supplier supplier = getSupplier(productRequest.getSupplierId());

        Product product = new Product();
        product.setName(productRequest.getName());
        product.setPrice(productRequest.getPrice());
        product.setStock(productRequest.getStock());
        product.setCategory(category);
        product.setSupplier(supplier);

        Product savedProduct = productRepository.save(product);

        ProductDTO productDTO =
                modelMapper.map(savedProduct, ProductDTO.class);

        productDTO.setCategoryId(savedProduct.getCategory().getId());
        productDTO.setCategoryName(savedProduct.getCategory().getName());
        productDTO.setSupplierId(savedProduct.getSupplier().getId());
        productDTO.setSupplierName(savedProduct.getSupplier().getName());

        return productDTO;
    }

    public ProductDTO updateProduct(Long id, ProductRequest productRequest) {
        Product product = getProduct(id);

        if (productRepository.existsByNameIgnoreCaseAndIdNot(
                productRequest.getName(), id)) {
            throw new APIException(
                    "a product named '" + productRequest.getName() + "' already exists");
        }

        int oldPrice = product.getPrice();
        int newPrice = productRequest.getPrice();

        if (Math.abs((long) newPrice - oldPrice) > oldPrice / 2L) {
            throw new APIException(
                    "the price cannot change by more than half in one update: it was "
                            + oldPrice + " and the new one is " + newPrice);
        }

        product.setName(productRequest.getName());
        product.setPrice(newPrice);
        product.setStock(productRequest.getStock());
        product.setCategory(getCategory(productRequest.getCategoryId()));
        product.setSupplier(getSupplier(productRequest.getSupplierId()));

        Product savedProduct = productRepository.save(product);

        ProductDTO productDTO =
                modelMapper.map(savedProduct, ProductDTO.class);

        productDTO.setCategoryId(savedProduct.getCategory().getId());
        productDTO.setCategoryName(savedProduct.getCategory().getName());
        productDTO.setSupplierId(savedProduct.getSupplier().getId());
        productDTO.setSupplierName(savedProduct.getSupplier().getName());

        return productDTO;
    }

    public void deleteProduct(Long id) {
        Product product = getProduct(id);
        productRepository.delete(product);
    }

    public ProductDTO sellProduct(Long id, int quantity) {
        Product product = getProduct(id);

        if (quantity > product.getStock()) {
            throw new APIException(
                    "not enough stock for '" + product.getName() + "': asked for "
                            + quantity + " and only " + product.getStock() + " left");
        }

        product.setStock(product.getStock() - quantity);

        Product savedProduct = productRepository.save(product);

        ProductDTO productDTO =
                modelMapper.map(savedProduct, ProductDTO.class);

        productDTO.setCategoryId(savedProduct.getCategory().getId());
        productDTO.setCategoryName(savedProduct.getCategory().getName());
        productDTO.setSupplierId(savedProduct.getSupplier().getId());
        productDTO.setSupplierName(savedProduct.getSupplier().getName());

        return productDTO;
    }

    public ProductDTO restockProduct(Long id, int quantity) {
        Product product = getProduct(id);

        product.setStock(product.getStock() + quantity);

        Product savedProduct = productRepository.save(product);

        ProductDTO productDTO =
                modelMapper.map(savedProduct, ProductDTO.class);

        productDTO.setCategoryId(savedProduct.getCategory().getId());
        productDTO.setCategoryName(savedProduct.getCategory().getName());
        productDTO.setSupplierId(savedProduct.getSupplier().getId());
        productDTO.setSupplierName(savedProduct.getSupplier().getName());

        return productDTO;
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product", "id", id));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category", "id", id));
    }

    private Supplier getSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Supplier", "id", id));
    }
}
