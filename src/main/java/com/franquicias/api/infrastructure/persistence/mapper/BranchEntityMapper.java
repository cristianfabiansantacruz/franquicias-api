package com.franquicias.api.infrastructure.persistence.mapper;

import com.franquicias.api.domain.model.Branch;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.infrastructure.persistence.entity.BranchEntity;

public final class BranchEntityMapper {

	private BranchEntityMapper() {
	}

	public static BranchEntity toEntity(Branch branch) {
		return new BranchEntity(branch.id(), branch.franchiseId(), branch.name().value());
	}

	public static Branch toDomain(BranchEntity entity) {
		return new Branch(entity.id(), entity.franchiseId(), new Name(entity.name()));
	}

}
