package com.franquicias.api.application.service;

import java.util.UUID;

import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.domain.model.PageResult;
import com.franquicias.api.domain.model.TopStockProduct;
import reactor.core.publisher.Mono;

public interface FranchiseService {

	Mono<Franchise> create(String name);

	Mono<Franchise> rename(UUID id, String name);

	Mono<PageResult<TopStockProduct>> findTopStockProducts(UUID id, int page, int size);

}
