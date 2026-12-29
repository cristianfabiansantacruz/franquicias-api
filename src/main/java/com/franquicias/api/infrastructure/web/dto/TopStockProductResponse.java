package com.franquicias.api.infrastructure.web.dto;

import java.util.UUID;

/** Producto con más stock de una sucursal, indicando a cuál pertenece. */
public record TopStockProductResponse(UUID productId, String productName, int stock, UUID branchId,
		String branchName) {
}
