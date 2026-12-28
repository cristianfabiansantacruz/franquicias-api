package com.franquicias.api.infrastructure.persistence.entity;

import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/** Sucursal; {@code franchiseId} apunta a la franquicia a la que pertenece. */
@Table("branches")
public record BranchEntity(@Id UUID id, UUID franchiseId, String name) {
}
