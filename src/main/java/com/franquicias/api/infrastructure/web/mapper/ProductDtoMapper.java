package com.franquicias.api.infrastructure.web.mapper;

import com.franquicias.api.domain.model.Product;
import com.franquicias.api.infrastructure.web.dto.ProductResponse;

public final class ProductDtoMapper {

	private ProductDtoMapper() {
	}

	public static ProductResponse toResponse(Product product) {
		return new ProductResponse(product.id(), product.branchId(), product.name().value(), product.stock().value());
	}

}
