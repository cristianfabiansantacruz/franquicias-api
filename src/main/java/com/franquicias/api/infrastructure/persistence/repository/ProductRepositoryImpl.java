package com.franquicias.api.infrastructure.persistence.repository;

import java.util.UUID;

import com.franquicias.api.domain.exception.DuplicateNameException;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.model.PageResult;
import com.franquicias.api.domain.model.Product;
import com.franquicias.api.domain.model.Stock;
import com.franquicias.api.domain.model.TopStockProduct;
import com.franquicias.api.domain.repository.ProductRepository;
import com.franquicias.api.infrastructure.persistence.mapper.ProductEntityMapper;
import reactor.core.publisher.Mono;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Repository;

@Repository
class ProductRepositoryImpl implements ProductRepository {

	private final ProductR2dbcRepository repository;

	private final R2dbcEntityTemplate template;

	ProductRepositoryImpl(ProductR2dbcRepository repository, R2dbcEntityTemplate template) {
		this.repository = repository;
		this.template = template;
	}

	@Override
	public Mono<Product> insert(Product product) {
		// El id ya viene del dominio y save() lo trataría como una actualización.
		return template.insert(ProductEntityMapper.toEntity(product))
			.map(ProductEntityMapper::toDomain)
			.onErrorMap(DuplicateKeyException.class, ex -> DuplicateNameException.product());
	}

	@Override
	public Mono<Boolean> delete(UUID franchiseId, UUID branchId, UUID id) {
		return repository.deleteFromBranch(franchiseId, branchId, id).map(deleted -> deleted > 0);
	}

	@Override
	public Mono<Product> updateStock(UUID franchiseId, UUID branchId, UUID id, Stock stock) {
		return repository.updateStock(franchiseId, branchId, id, stock.value()).map(ProductEntityMapper::toDomain);
	}

	@Override
	public Mono<Product> updateName(UUID franchiseId, UUID branchId, UUID id, Name name) {
		return repository.updateName(franchiseId, branchId, id, name.value())
			.map(ProductEntityMapper::toDomain)
			.onErrorMap(DuplicateKeyException.class, ex -> DuplicateNameException.product());
	}

	@Override
	public Mono<PageResult<TopStockProduct>> findTopStock(UUID franchiseId, int page, int size) {
		var items = repository.findTopStock(franchiseId, size, (long) page * size)
			.map(ProductEntityMapper::toDomain)
			.collectList();
		return Mono.zip(items, repository.countTopStock(franchiseId), PageResult::new);
	}

}
