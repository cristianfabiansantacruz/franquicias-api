package com.franquicias.api.application.service.impl;

import java.util.UUID;

import com.franquicias.api.application.service.ProductService;
import com.franquicias.api.domain.exception.NotFoundException;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.model.Product;
import com.franquicias.api.domain.model.Stock;
import com.franquicias.api.domain.repository.BranchRepository;
import com.franquicias.api.domain.repository.ProductRepository;
import reactor.core.publisher.Mono;

import org.springframework.stereotype.Service;

@Service
class ProductServiceImpl implements ProductService {

	private final BranchRepository branches;

	private final ProductRepository products;

	ProductServiceImpl(BranchRepository branches, ProductRepository products) {
		this.branches = branches;
		this.products = products;
	}

	@Override
	public Mono<Product> add(UUID franchiseId, UUID branchId, String name, int stock) {
		return Mono.fromSupplier(() -> Product.create(branchId, new Name(name), new Stock(stock)))
			.flatMap(product -> branches.exists(franchiseId, branchId)
				.filter(Boolean::booleanValue)
				.switchIfEmpty(Mono.error(() -> NotFoundException.branch(franchiseId, branchId)))
				.flatMap(found -> products.insert(product)));
	}

	@Override
	public Mono<Void> remove(UUID franchiseId, UUID branchId, UUID id) {
		return products.delete(franchiseId, branchId, id)
			.filter(Boolean::booleanValue)
			.switchIfEmpty(Mono.error(() -> NotFoundException.product(branchId, id)))
			.then();
	}

	@Override
	public Mono<Product> changeStock(UUID franchiseId, UUID branchId, UUID id, int stock) {
		return Mono.fromSupplier(() -> new Stock(stock))
			.flatMap(newStock -> products.updateStock(franchiseId, branchId, id, newStock))
			.switchIfEmpty(Mono.error(() -> NotFoundException.product(branchId, id)));
	}

	@Override
	public Mono<Product> rename(UUID franchiseId, UUID branchId, UUID id, String name) {
		return Mono.fromSupplier(() -> new Name(name))
			.flatMap(newName -> products.updateName(franchiseId, branchId, id, newName))
			.switchIfEmpty(Mono.error(() -> NotFoundException.product(branchId, id)));
	}

}
