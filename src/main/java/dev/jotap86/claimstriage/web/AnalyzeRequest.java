package dev.jotap86.claimstriage.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalyzeRequest(
        @NotBlank(message = "El texto de la reclamación no puede estar vacío")
        @Size(max = 5000, message = "El texto no puede superar los 5000 caracteres")
        String text) {
}
