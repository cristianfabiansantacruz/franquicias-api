package com.franquicias.api.infrastructure.persistence.entity;

import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/** Producto; {@code branchId} apunta a la sucursal que lo ofrece. */
@Table("products")
public record ProductEntity(@Id UUID id, UUID branchId, String name, int stock) {
}
