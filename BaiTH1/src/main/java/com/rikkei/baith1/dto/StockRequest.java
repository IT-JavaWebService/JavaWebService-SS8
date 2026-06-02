package com.rikkei.baith1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockRequest {
    @NotBlank(message = "Ma SKU ko dc de trong")
    private String sku;

    @NotBlank(message = "So luong khong duoc de trong ")
    @Positive(message = "So luong khong duoc be hon 0")
    private Integer quantity;
}
