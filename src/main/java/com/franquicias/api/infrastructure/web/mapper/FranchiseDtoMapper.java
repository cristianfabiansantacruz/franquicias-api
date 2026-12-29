package com.franquicias.api.infrastructure.web.mapper;

import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.domain.model.TopStockProduct;
import com.franquicias.api.infrastructure.web.dto.FranchiseResponse;
import com.franquicias.api.infrastructure.web.dto.TopStockProductResponse;

public final class FranchiseDtoMapper {

	private FranchiseDtoMapper() {
	}

	public static FranchiseResponse toResponse(Franchise franchise) {
		return new FranchiseResponse(franchise.id(), franchise.name().value());
	}

	public static TopStockProductResponse toResponse(TopStockProduct product) {
		return new TopStockProductResponse(product.productId(), product.productName(), product.stock(),
				product.branchId(), product.branchName());
	}

}
