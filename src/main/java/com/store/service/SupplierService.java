
package com.store.service;

import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.exception.APIException;
import com.store.exception.ResourceNotFoundException;
import com.store.model.Product;
import com.store.model.Supplier;
import com.store.payload.ProductDTO;
import com.store.payload.SupplierDTO;
import com.store.payload.SupplierRequest;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public SupplierService(SupplierRepository supplierRepository,
                           ProductRepository productRepository,
                           ModelMapper modelMapper) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.modelMapper = modelMapper;
    }

    public List<SupplierDTO> getAllSuppliers() {
        return supplierRepository.findAll()
                .stream()
                .map(supplier -> modelMapper.map(supplier, SupplierDTO.class))
                .toList();
    }

    public SupplierDTO getSupplierById(Long id) {
        return modelMapper.map(getSupplier(id), SupplierDTO.class);
    }

    public SupplierDTO createSupplier(SupplierRequest supplierRequest) {
        if (supplierRepository.existsByNameIgnoreCase(supplierRequest.getName())) {
            throw new APIException(
                    "a supplier named '" + supplierRequest.getName() + "' already exists");
        }

        Supplier supplier = new Supplier();
        supplier.setName(supplierRequest.getName());
        supplier.setPhone(supplierRequest.getPhone());
        supplier.setCity(supplierRequest.getCity());

        Supplier savedSupplier = supplierRepository.save(supplier);

        return modelMapper.map(savedSupplier, SupplierDTO.class);
    }

    public SupplierDTO updateSupplier(Long id, SupplierRequest supplierRequest) {
        Supplier supplier = getSupplier(id);

        if (supplierRepository.existsByNameIgnoreCaseAndIdNot(
                supplierRequest.getName(), id)) {
            throw new APIException(
                    "a supplier named '" + supplierRequest.getName() + "' already exists");
        }

        supplier.setName(supplierRequest.getName());
        supplier.setPhone(supplierRequest.getPhone());
        supplier.setCity(supplierRequest.getCity());

        Supplier savedSupplier = supplierRepository.save(supplier);

        return modelMapper.map(savedSupplier, SupplierDTO.class);
    }

    public void deleteSupplier(Long id) {
        Supplier supplier = getSupplier(id);

        if (productRepository.countBySupplierId(id) > 0) {
            throw new APIException(
                    "supplier " + id + " still has products, so it cannot be deleted");
        }

        supplierRepository.delete(supplier);
    }

    public List<ProductDTO> getProductsBySupplier(Long id) {
        getSupplier(id);

        return productRepository.findBySupplierId(id)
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

    private Supplier getSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Supplier", "id", id));
    }
}
