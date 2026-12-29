package com.franquicias.api.infrastructure.web.mapper;

import com.franquicias.api.domain.model.Branch;
import com.franquicias.api.infrastructure.web.dto.BranchResponse;

public final class BranchDtoMapper {

	private BranchDtoMapper() {
	}

	public static BranchResponse toResponse(Branch branch) {
		return new BranchResponse(branch.id(), branch.franchiseId(), branch.name().value());
	}

}
