package com.franquicias.api.domain.model;

import com.franquicias.api.domain.exception.InvalidDataException;

/** Nombre normalizado: sin espacios en los extremos, no vacío y con longitud acotada. */
public record Name(String value) {

	public static final int MAX_LENGTH = 100;

	public Name {
		if (value == null || value.isBlank()) {
			throw new InvalidDataException("El nombre es obligatorio");
		}
		value = value.strip();
		if (value.length() > MAX_LENGTH) {
			throw new InvalidDataException("El nombre no puede superar " + MAX_LENGTH + " caracteres");
		}
	}

}
