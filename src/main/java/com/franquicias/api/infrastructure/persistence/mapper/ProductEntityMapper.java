package com.franquicias.api.infrastructure.persistence.mapper;

import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.model.Product;
import com.franquicias.api.domain.model.Stock;
import com.franquicias.api.domain.model.TopStockProduct;
import com.franquicias.api.infrastructure.persistence.entity.ProductEntity;
import com.franquicias.api.infrastructure.persistence.entity.TopStockProductRow;

public final class ProductEntityMapper {

	private ProductEntityMapper() {
	}

	public static ProductEntity toEntity(Product product) {
		return new ProductEntity(product.id(), product.branchId(), product.name().value(), product.stock().value());
	}

	public static Product toDomain(ProductEntity entity) {
		return new Product(entity.id(), entity.branchId(), new Name(entity.name()), new Stock(entity.stock()));
	}

	public static TopStockProduct toDomain(TopStockProductRow row) {
		return new TopStockProduct(row.branchId(), row.branchName(), row.productId(), row.productName(), row.stock());
	}

}
