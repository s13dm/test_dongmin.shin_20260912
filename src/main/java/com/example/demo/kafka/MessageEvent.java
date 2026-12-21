package com.example.demo.kafka;

import jakarta.validation.constraints.NotBlank;

public record MessageEvent(@NotBlank String key, @NotBlank String message) {
}
