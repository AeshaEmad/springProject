
package com.store.service;

import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.exception.APIException;
import com.store.exception.ResourceNotFoundException;
import com.store.model.Category;
import com.store.model.Product;
import com.store.payload.CategoryDTO;
import com.store.payload.CategoryRequest;
import com.store.payload.ProductDTO;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public CategoryService(CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           ModelMapper modelMapper) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.modelMapper = modelMapper;
    }

    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(category -> {
                    CategoryDTO categoryDTO =
                            modelMapper.map(category, CategoryDTO.class);

                    List<Product> products =
                            productRepository.findByCategoryId(category.getId());

                    long stockValue = 0;

                    for (Product product : products) {
                        stockValue += (long) product.getPrice() * product.getStock();
                    }

                    categoryDTO.setProductCount(products.size());
                    categoryDTO.setStockValue(stockValue);

                    return categoryDTO;
                })
                .toList();
    }

    public CategoryDTO getCategoryById(Long id) {
        Category category = getCategory(id);

        CategoryDTO categoryDTO =
                modelMapper.map(category, CategoryDTO.class);

        List<Product> products =
                productRepository.findByCategoryId(category.getId());

        long stockValue = 0;

        for (Product product : products) {
            stockValue += (long) product.getPrice() * product.getStock();
        }

        categoryDTO.setProductCount(products.size());
        categoryDTO.setStockValue(stockValue);

        return categoryDTO;
    }

    public CategoryDTO createCategory(CategoryRequest categoryRequest) {
        if (categoryRepository.existsByNameIgnoreCase(categoryRequest.getName())) {
            throw new APIException(
                    "a category named '" + categoryRequest.getName() + "' already exists");
        }

        Category category = new Category();
        category.setName(categoryRequest.getName());

        Category savedCategory = categoryRepository.save(category);

        CategoryDTO categoryDTO =
                modelMapper.map(savedCategory, CategoryDTO.class);

        categoryDTO.setProductCount(0);
        categoryDTO.setStockValue(0);

        return categoryDTO;
    }

    public CategoryDTO updateCategory(Long id, CategoryRequest categoryRequest) {
        Category category = getCategory(id);

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(
                categoryRequest.getName(), id)) {
            throw new APIException(
                    "a category named '" + categoryRequest.getName() + "' already exists");
        }

        category.setName(categoryRequest.getName());

        Category savedCategory = categoryRepository.save(category);

        CategoryDTO categoryDTO =
                modelMapper.map(savedCategory, CategoryDTO.class);

        List<Product> products =
                productRepository.findByCategoryId(savedCategory.getId());

        long stockValue = 0;

        for (Product product : products) {
            stockValue += (long) product.getPrice() * product.getStock();
        }

        categoryDTO.setProductCount(products.size());
        categoryDTO.setStockValue(stockValue);

        return categoryDTO;
    }

    public void deleteCategory(Long id) {
        Category category = getCategory(id);

        if (productRepository.countByCategoryId(id) > 0) {
            throw new APIException(
                    "category " + id + " still has products, so it cannot be deleted");
        }

        categoryRepository.delete(category);
    }

    public List<ProductDTO> getProductsByCategory(Long id) {
        getCategory(id);

        return productRepository.findByCategoryId(id)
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

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category", "id", id));
    }
}
