package com.franquicias.api.infrastructure.web.controller;

import java.util.UUID;

import com.franquicias.api.application.service.ProductService;
import com.franquicias.api.infrastructure.web.dto.CreateProductRequest;
import com.franquicias.api.infrastructure.web.dto.ProductResponse;
import com.franquicias.api.infrastructure.web.dto.UpdateNameRequest;
import com.franquicias.api.infrastructure.web.dto.UpdateStockRequest;
import com.franquicias.api.infrastructure.web.mapper.ProductDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Productos")
@RestController
@RequestMapping("/api/franchises/{franchiseId}/branches/{branchId}/products")
class ProductController {

	private static final Logger log = LoggerFactory.getLogger(ProductController.class);

	private final ProductService productService;

	ProductController(ProductService productService) {
		this.productService = productService;
	}

	@Operation(summary = "Agregar un producto")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Mono<ProductResponse> add(@PathVariable UUID franchiseId, @PathVariable UUID branchId,
			@Valid @RequestBody CreateProductRequest request) {
		return productService.add(franchiseId, branchId, request.name(), request.stock())
			.doOnNext(product -> log.info("Producto agregado: id={}, sucursal={}", product.id(), branchId))
			.map(ProductDtoMapper::toResponse);
	}

	@Operation(summary = "Eliminar un producto")
	@DeleteMapping("/{productId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	Mono<Void> remove(@PathVariable UUID franchiseId, @PathVariable UUID branchId, @PathVariable UUID productId) {
		return productService.remove(franchiseId, branchId, productId)
			.doOnSuccess(done -> log.info("Producto eliminado: id={}, sucursal={}", productId, branchId));
	}

	@Operation(summary = "Modificar el stock de un producto")
	@PatchMapping("/{productId}/stock")
	Mono<ProductResponse> changeStock(@PathVariable UUID franchiseId, @PathVariable UUID branchId,
			@PathVariable UUID productId, @Valid @RequestBody UpdateStockRequest request) {
		return productService.changeStock(franchiseId, branchId, productId, request.stock())
			.doOnNext(product -> log.info("Stock modificado: id={}, stock={}", product.id(), product.stock().value()))
			.map(ProductDtoMapper::toResponse);
	}

	@Operation(summary = "Cambiar el nombre de un producto")
	@PatchMapping("/{productId}/name")
	Mono<ProductResponse> rename(@PathVariable UUID franchiseId, @PathVariable UUID branchId,
			@PathVariable UUID productId, @Valid @RequestBody UpdateNameRequest request) {
		return productService.rename(franchiseId, branchId, productId, request.name())
			.doOnNext(product -> log.info("Producto renombrado: id={}, sucursal={}", product.id(), branchId))
			.map(ProductDtoMapper::toResponse);
	}

}
