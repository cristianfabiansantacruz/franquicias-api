package com.franquicias.api.infrastructure.persistence.repository;

import java.util.UUID;

import com.franquicias.api.domain.exception.DuplicateNameException;
import com.franquicias.api.domain.model.Branch;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.repository.BranchRepository;
import com.franquicias.api.infrastructure.persistence.mapper.BranchEntityMapper;
import reactor.core.publisher.Mono;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Repository;

@Repository
class BranchRepositoryImpl implements BranchRepository {

	private final BranchR2dbcRepository repository;

	private final R2dbcEntityTemplate template;

	BranchRepositoryImpl(BranchR2dbcRepository repository, R2dbcEntityTemplate template) {
		this.repository = repository;
		this.template = template;
	}

	@Override
	public Mono<Branch> insert(Branch branch) {
		// El id ya viene del dominio y save() lo trataría como una actualización.
		return template.insert(BranchEntityMapper.toEntity(branch))
			.map(BranchEntityMapper::toDomain)
			.onErrorMap(DuplicateKeyException.class, ex -> DuplicateNameException.branch());
	}

	@Override
	public Mono<Boolean> exists(UUID franchiseId, UUID id) {
		return repository.existsByIdAndFranchiseId(id, franchiseId);
	}

	@Override
	public Mono<Branch> updateName(UUID franchiseId, UUID id, Name name) {
		return repository.updateName(franchiseId, id, name.value())
			.map(BranchEntityMapper::toDomain)
			.onErrorMap(DuplicateKeyException.class, ex -> DuplicateNameException.branch());
	}

}
