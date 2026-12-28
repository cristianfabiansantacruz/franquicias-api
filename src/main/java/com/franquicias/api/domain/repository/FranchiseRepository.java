package com.franquicias.api.domain.repository;

import java.util.UUID;

import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.domain.model.Name;
import reactor.core.publisher.Mono;

public interface FranchiseRepository {

	Mono<Franchise> insert(Franchise franchise);

	Mono<Boolean> exists(UUID id);

	/** Devuelve la franquicia actualizada, o vacío si no existe. */
	Mono<Franchise> updateName(UUID id, Name name);

}
