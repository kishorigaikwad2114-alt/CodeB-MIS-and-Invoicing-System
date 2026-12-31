package com.codeb.ims.dto;

import jakarta.validation.constraints.NotNull;

public record GroupStatusRequest(@NotNull Boolean active) {
}
