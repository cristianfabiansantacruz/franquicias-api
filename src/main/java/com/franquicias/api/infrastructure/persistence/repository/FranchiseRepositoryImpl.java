package com.franquicias.api.infrastructure.persistence.repository;

import java.util.UUID;

import com.franquicias.api.domain.exception.DuplicateNameException;
import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.repository.FranchiseRepository;
import com.franquicias.api.infrastructure.persistence.mapper.FranchiseEntityMapper;
import reactor.core.publisher.Mono;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Repository;

@Repository
class FranchiseRepositoryImpl implements FranchiseRepository {

	private final FranchiseR2dbcRepository repository;

	private final R2dbcEntityTemplate template;

	FranchiseRepositoryImpl(FranchiseR2dbcRepository repository, R2dbcEntityTemplate template) {
		this.repository = repository;
		this.template = template;
	}

	@Override
	public Mono<Franchise> insert(Franchise franchise) {
		// El id ya viene del dominio y save() lo trataría como una actualización.
		return template.insert(FranchiseEntityMapper.toEntity(franchise))
			.map(FranchiseEntityMapper::toDomain)
			.onErrorMap(DuplicateKeyException.class, ex -> DuplicateNameException.franchise());
	}

	@Override
	public Mono<Boolean> exists(UUID id) {
		return repository.existsById(id);
	}

	@Override
	public Mono<Franchise> updateName(UUID id, Name name) {
		return repository.updateName(id, name.value())
			.map(FranchiseEntityMapper::toDomain)
			.onErrorMap(DuplicateKeyException.class, ex -> DuplicateNameException.franchise());
	}

}
