package com.franquicias.api.domain.model;

import java.util.UUID;

/** Producto con mayor stock de una sucursal, junto con la sucursal a la que pertenece. */
public record TopStockProduct(UUID branchId, String branchName, UUID productId, String productName, int stock) {
}
