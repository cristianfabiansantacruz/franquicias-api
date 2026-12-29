package com.franquicias.api.infrastructure.web.dto;

import com.franquicias.api.domain.model.Name;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = Name.MAX_LENGTH, message = "El nombre no puede superar {max} caracteres")
		String name,
		@NotNull(message = "El stock es obligatorio")
		@PositiveOrZero(message = "El stock no puede ser negativo")
		Integer stock) {
}
