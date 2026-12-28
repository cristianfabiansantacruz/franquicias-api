package com.franquicias.api.domain.repository;

import java.util.UUID;

import com.franquicias.api.domain.model.Branch;
import com.franquicias.api.domain.model.Name;
import reactor.core.publisher.Mono;

public interface BranchRepository {

	Mono<Branch> insert(Branch branch);

	Mono<Boolean> exists(UUID franchiseId, UUID id);

	/** Devuelve la sucursal actualizada, o vacío si no existe en la franquicia. */
	Mono<Branch> updateName(UUID franchiseId, UUID id, Name name);

}
