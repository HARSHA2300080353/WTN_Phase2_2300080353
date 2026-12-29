package com.shopverse.inventory.dto;

import java.math.BigDecimal;

public record ProductInfo(

        Long id,

        String sku,

        String name,

        BigDecimal price,

        boolean active

) {
}