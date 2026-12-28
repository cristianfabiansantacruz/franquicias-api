package com.franquicias.api.domain.model;

import java.util.UUID;

public record Franchise(UUID id, Name name) {

	public static Franchise create(Name name) {
		return new Franchise(UUID.randomUUID(), name);
	}

}
