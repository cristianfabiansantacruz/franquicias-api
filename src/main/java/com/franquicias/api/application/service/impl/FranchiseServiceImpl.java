package com.franquicias.api.application.service.impl;

import java.util.UUID;

import com.franquicias.api.application.service.FranchiseService;
import com.franquicias.api.domain.exception.NotFoundException;
import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.model.PageResult;
import com.franquicias.api.domain.model.TopStockProduct;
import com.franquicias.api.domain.repository.FranchiseRepository;
import com.franquicias.api.domain.repository.ProductRepository;
import reactor.core.publisher.Mono;

import org.springframework.stereotype.Service;

@Service
class FranchiseServiceImpl implements FranchiseService {

	private final FranchiseRepository franchises;

	private final ProductRepository products;

	FranchiseServiceImpl(FranchiseRepository franchises, ProductRepository products) {
		this.franchises = franchises;
		this.products = products;
	}

	@Override
	public Mono<Franchise> create(String name) {
		return Mono.fromSupplier(() -> Franchise.create(new Name(name))).flatMap(franchises::insert);
	}

	@Override
	public Mono<Franchise> rename(UUID id, String name) {
		return Mono.fromSupplier(() -> new Name(name))
			.flatMap(newName -> franchises.updateName(id, newName))
			.switchIfEmpty(Mono.error(() -> NotFoundException.franchise(id)));
	}

	@Override
	public Mono<PageResult<TopStockProduct>> findTopStockProducts(UUID id, int page, int size) {
		return franchises.exists(id)
			.filter(Boolean::booleanValue)
			.switchIfEmpty(Mono.error(() -> NotFoundException.franchise(id)))
			.flatMap(found -> products.findTopStock(id, page, size));
	}

}
