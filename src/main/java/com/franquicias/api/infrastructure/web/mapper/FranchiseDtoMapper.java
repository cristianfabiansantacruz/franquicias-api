package com.franquicias.api.infrastructure.web.mapper;

import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.infrastructure.web.dto.FranchiseResponse;

public final class FranchiseDtoMapper {

	private FranchiseDtoMapper() {
	}

	public static FranchiseResponse toResponse(Franchise franchise) {
		return new FranchiseResponse(franchise.id(), franchise.name().value());
	}

}
