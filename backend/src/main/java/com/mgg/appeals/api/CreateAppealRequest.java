package com.mgg.appeals.api;

import jakarta.validation.constraints.NotBlank;

public record CreateAppealRequest(
        @NotBlank String customerName,
        @NotBlank String subject,
        @NotBlank String message
) {
}
