package com.franquicias.api.domain.exception;

public class DuplicateNameException extends RuntimeException {

	private DuplicateNameException(String message) {
		super(message);
	}

	public static DuplicateNameException franchise() {
		return new DuplicateNameException("Ya existe una franquicia con ese nombre");
	}

	public static DuplicateNameException branch() {
		return new DuplicateNameException("Ya existe una sucursal con ese nombre en la franquicia");
	}

	public static DuplicateNameException product() {
		return new DuplicateNameException("Ya existe un producto con ese nombre en la sucursal");
	}

}
