package com.store.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SupplierRequest {

    @NotBlank(message = "name is required")
    @Size(max = 255, message = "name must be at most 255 characters")
    private String name;

    @Size(max = 20, message = "phone must be at most 20 characters")
    private String phone;

    @NotBlank(message = "city is required")
    @Size(max = 60, message = "city must be at most 60 characters")
    private String city;
}
