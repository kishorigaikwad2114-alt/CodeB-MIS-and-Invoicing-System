package com.codeb.ims.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GroupRequest(
        @NotBlank(message = "Group name is required.")
        @Size(max = 255, message = "Group name must be 255 characters or fewer.")
        String groupName) {
}
