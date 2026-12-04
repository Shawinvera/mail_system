package com.mailflow.api.dto;

import jakarta.validation.constraints.NotNull;

public record StarRequest(@NotNull Boolean starred) {
}
