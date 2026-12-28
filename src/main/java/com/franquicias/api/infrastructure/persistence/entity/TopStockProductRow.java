package com.franquicias.api.infrastructure.persistence.entity;

import java.util.UUID;

/** Fila de la consulta de productos con más stock por sucursal. */
public record TopStockProductRow(UUID branchId, String branchName, UUID productId, String productName, int stock) {
}
