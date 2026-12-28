package com.franquicias.api.domain.model;

import java.util.UUID;

public record Branch(UUID id, UUID franchiseId, Name name) {

	public static Branch create(UUID franchiseId, Name name) {
		return new Branch(UUID.randomUUID(), franchiseId, name);
	}

}
