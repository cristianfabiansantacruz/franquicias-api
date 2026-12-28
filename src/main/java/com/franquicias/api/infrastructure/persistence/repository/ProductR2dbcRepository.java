package com.franquicias.api.infrastructure.persistence.repository;

import java.util.UUID;

import com.franquicias.api.infrastructure.persistence.entity.ProductEntity;
import com.franquicias.api.infrastructure.persistence.entity.TopStockProductRow;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

interface ProductR2dbcRepository extends ReactiveCrudRepository<ProductEntity, UUID> {

	/** Devuelve el producto actualizado, o vacío si no existe en la sucursal. */
	@Query("""
			UPDATE products p SET stock = :stock FROM branches b
			WHERE p.id = :id AND p.branch_id = :branchId
			  AND b.id = p.branch_id AND b.franchise_id = :franchiseId
			RETURNING p.*
			""")
	Mono<ProductEntity> updateStock(UUID franchiseId, UUID branchId, UUID id, int stock);

	/** Devuelve el producto actualizado, o vacío si no existe en la sucursal. */
	@Query("""
			UPDATE products p SET name = :name FROM branches b
			WHERE p.id = :id AND p.branch_id = :branchId
			  AND b.id = p.branch_id AND b.franchise_id = :franchiseId
			RETURNING p.*
			""")
	Mono<ProductEntity> updateName(UUID franchiseId, UUID branchId, UUID id, String name);

	/** Devuelve la cantidad de productos eliminados: 1 o 0. */
	@Modifying
	@Query("""
			DELETE FROM products p USING branches b
			WHERE p.id = :id AND p.branch_id = :branchId
			  AND b.id = p.branch_id AND b.franchise_id = :franchiseId
			""")
	Mono<Integer> deleteFromBranch(UUID franchiseId, UUID branchId, UUID id);

	/**
	 * Productos con más stock de cada sucursal. RANK asigna 1 a todos los empatados, y las
	 * sucursales sin productos no aparecen.
	 */
	@Query("""
			SELECT branch_id, branch_name, product_id, product_name, stock
			FROM (
			    SELECT b.id AS branch_id, b.name AS branch_name,
			           p.id AS product_id, p.name AS product_name, p.stock,
			           RANK() OVER (PARTITION BY b.id ORDER BY p.stock DESC) AS stock_rank
			    FROM branches b
			    JOIN products p ON p.branch_id = b.id
			    WHERE b.franchise_id = :franchiseId
			) ranked
			WHERE stock_rank = 1
			ORDER BY branch_name, branch_id, product_name, product_id
			LIMIT :limit OFFSET :offset
			""")
	Flux<TopStockProductRow> findTopStock(UUID franchiseId, int limit, long offset);

	/** Total de resultados de {@link #findTopStock}, sin paginar. */
	@Query("""
			SELECT COUNT(*)
			FROM (
			    SELECT RANK() OVER (PARTITION BY b.id ORDER BY p.stock DESC) AS stock_rank
			    FROM branches b
			    JOIN products p ON p.branch_id = b.id
			    WHERE b.franchise_id = :franchiseId
			) ranked
			WHERE stock_rank = 1
			""")
	Mono<Long> countTopStock(UUID franchiseId);

}
