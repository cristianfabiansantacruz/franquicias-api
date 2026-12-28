package com.franquicias.api.domain.model;

import com.franquicias.api.domain.exception.InvalidDataException;

public record Stock(int value) {

	public Stock {
		if (value < 0) {
			throw new InvalidDataException("El stock no puede ser negativo");
		}
	}

}
