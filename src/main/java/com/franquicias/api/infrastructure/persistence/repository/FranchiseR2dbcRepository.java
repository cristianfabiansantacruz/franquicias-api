package com.franquicias.api.infrastructure.persistence.repository;

import java.util.UUID;

import com.franquicias.api.infrastructure.persistence.entity.FranchiseEntity;
import reactor.core.publisher.Mono;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

interface FranchiseR2dbcRepository extends ReactiveCrudRepository<FranchiseEntity, UUID> {

	@Query("UPDATE franchises SET name = :name WHERE id = :id RETURNING *")
	Mono<FranchiseEntity> updateName(UUID id, String name);

}
