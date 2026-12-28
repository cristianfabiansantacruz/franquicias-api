package com.franquicias.api.infrastructure.persistence.mapper;

import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.infrastructure.persistence.entity.FranchiseEntity;

public final class FranchiseEntityMapper {

	private FranchiseEntityMapper() {
	}

	public static FranchiseEntity toEntity(Franchise franchise) {
		return new FranchiseEntity(franchise.id(), franchise.name().value());
	}

	public static Franchise toDomain(FranchiseEntity entity) {
		return new Franchise(entity.id(), new Name(entity.name()));
	}

}
