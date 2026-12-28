package com.franquicias.api.domain.repository;

import java.util.UUID;

import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.model.PageResult;
import com.franquicias.api.domain.model.Product;
import com.franquicias.api.domain.model.Stock;
import com.franquicias.api.domain.model.TopStockProduct;
import reactor.core.publisher.Mono;

/** Los cambios exigen que el producto pertenezca a la sucursal y esta a la franquicia indicada. */
public interface ProductRepository {

	Mono<Product> insert(Product product);

	/** Indica si se eliminó el producto. */
	Mono<Boolean> delete(UUID franchiseId, UUID branchId, UUID id);

	/** Devuelve el producto actualizado, o vacío si no existe en la sucursal. */
	Mono<Product> updateStock(UUID franchiseId, UUID branchId, UUID id, Stock stock);

	/** Devuelve el producto actualizado, o vacío si no existe en la sucursal. */
	Mono<Product> updateName(UUID franchiseId, UUID branchId, UUID id, Name name);

	/** Productos con más stock de cada sucursal; incluye empates y omite sucursales sin productos. */
	Mono<PageResult<TopStockProduct>> findTopStock(UUID franchiseId, int page, int size);

}
