package com.shopverse.product.dto;

import jakarta.validation.constraints.*;

public record ReviewRequest(

        @NotNull(message = "Rating is required") @Min(value = 1, message = "Minimum rating is 1") @Max(value = 5, message = "Maximum rating is 5") Integer rating,

        @Size(max = 2000) String comment

) {
}