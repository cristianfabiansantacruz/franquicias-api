package com.franquicias.api.infrastructure.persistence.repository;

import java.util.UUID;

import com.franquicias.api.infrastructure.persistence.entity.BranchEntity;
import reactor.core.publisher.Mono;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

interface BranchR2dbcRepository extends ReactiveCrudRepository<BranchEntity, UUID> {

	Mono<Boolean> existsByIdAndFranchiseId(UUID id, UUID franchiseId);

	@Query("UPDATE branches SET name = :name WHERE id = :id AND franchise_id = :franchiseId RETURNING *")
	Mono<BranchEntity> updateName(UUID franchiseId, UUID id, String name);

}
