package com.mgg.appeals.api;

import jakarta.validation.constraints.NotBlank;

public record OfficerResponseRequest(@NotBlank String response) {
}
