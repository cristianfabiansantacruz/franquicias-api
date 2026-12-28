package com.franquicias.api.infrastructure.persistence.entity;

import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("franchises")
public record FranchiseEntity(@Id UUID id, String name) {
}
