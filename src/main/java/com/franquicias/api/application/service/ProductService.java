package com.franquicias.api.application.service;

import java.util.UUID;

import com.franquicias.api.domain.model.Product;
import reactor.core.publisher.Mono;

public interface ProductService {

	Mono<Product> add(UUID franchiseId, UUID branchId, String name, int stock);

	Mono<Void> remove(UUID franchiseId, UUID branchId, UUID id);

	Mono<Product> changeStock(UUID franchiseId, UUID branchId, UUID id, int stock);

	Mono<Product> rename(UUID franchiseId, UUID branchId, UUID id, String name);

}
