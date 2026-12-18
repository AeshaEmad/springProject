package com.store.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDTO {

    private Long id;

    private String name;

    private int price;

    private int stock;

    private Long categoryId;

    private String categoryName;

    private Long supplierId;

    private String supplierName;
}
