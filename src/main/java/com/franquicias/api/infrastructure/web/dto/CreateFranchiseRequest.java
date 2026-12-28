package com.franquicias.api.infrastructure.web.dto;

import com.franquicias.api.domain.model.Name;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateFranchiseRequest(
		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = Name.MAX_LENGTH, message = "El nombre no puede superar {max} caracteres")
		String name) {
}
