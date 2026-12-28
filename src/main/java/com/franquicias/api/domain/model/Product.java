package com.franquicias.api.domain.model;

import java.util.UUID;

public record Product(UUID id, UUID branchId, Name name, Stock stock) {

	public static Product create(UUID branchId, Name name, Stock stock) {
		return new Product(UUID.randomUUID(), branchId, name, stock);
	}

}
