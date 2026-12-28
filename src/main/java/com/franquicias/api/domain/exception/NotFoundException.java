package com.franquicias.api.domain.exception;

import java.util.UUID;

public class NotFoundException extends RuntimeException {

	private NotFoundException(String message) {
		super(message);
	}

	public static NotFoundException franchise(UUID id) {
		return new NotFoundException("No existe la franquicia " + id);
	}

	public static NotFoundException branch(UUID franchiseId, UUID id) {
		return new NotFoundException("No existe la sucursal " + id + " en la franquicia " + franchiseId);
	}

	public static NotFoundException product(UUID branchId, UUID id) {
		return new NotFoundException("No existe el producto " + id + " en la sucursal " + branchId);
	}

}
