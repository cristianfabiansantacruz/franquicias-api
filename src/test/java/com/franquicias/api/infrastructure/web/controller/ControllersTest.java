package com.franquicias.api.infrastructure.web.controller;

import java.util.List;
import java.util.UUID;

import com.franquicias.api.application.service.BranchService;
import com.franquicias.api.application.service.FranchiseService;
import com.franquicias.api.application.service.ProductService;
import com.franquicias.api.domain.exception.DuplicateNameException;
import com.franquicias.api.domain.exception.NotFoundException;
import com.franquicias.api.domain.model.Branch;
import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.model.PageResult;
import com.franquicias.api.domain.model.Product;
import com.franquicias.api.domain.model.Stock;
import com.franquicias.api.domain.model.TopStockProduct;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Prueba rutas, códigos HTTP y formato de las respuestas con los servicios simulados. */
@WebFluxTest
class ControllersTest {

	private static final UUID F = UUID.randomUUID();

	private static final UUID B = UUID.randomUUID();

	private static final UUID P = UUID.randomUUID();

	private static final String BRANCHES = "/api/franchises/" + F + "/branches";

	private static final String PRODUCTS = BRANCHES + "/" + B + "/products";

	@Autowired
	WebTestClient client;

	@MockitoBean
	FranchiseService franchises;

	@MockitoBean
	BranchService branches;

	@MockitoBean
	ProductService products;

	@Test
	void createsAndRenamesFranchise() {
		when(franchises.create("Café")).thenReturn(Mono.just(new Franchise(F, new Name("Café"))));
		when(franchises.rename(F, "Nuevo")).thenReturn(Mono.just(new Franchise(F, new Name("Nuevo"))));

		send(HttpMethod.POST, "/api/franchises", "{\"name\":\"Café\"}").expectStatus().isCreated()
			.expectBody()
			.jsonPath("$.id").isEqualTo(F.toString())
			.jsonPath("$.name").isEqualTo("Café");
		send(HttpMethod.PATCH, "/api/franchises/" + F + "/name", "{\"name\":\"Nuevo\"}").expectStatus().isOk()
			.expectBody()
			.jsonPath("$.name").isEqualTo("Nuevo");
	}

	@Test
	void addsAndRenamesBranch() {
		when(branches.add(F, "Centro")).thenReturn(Mono.just(new Branch(B, F, new Name("Centro"))));
		when(branches.rename(F, B, "Norte")).thenReturn(Mono.just(new Branch(B, F, new Name("Norte"))));

		send(HttpMethod.POST, BRANCHES, "{\"name\":\"Centro\"}").expectStatus().isCreated()
			.expectBody()
			.jsonPath("$.id").isEqualTo(B.toString())
			.jsonPath("$.franchiseId").isEqualTo(F.toString());
		send(HttpMethod.PATCH, BRANCHES + "/" + B + "/name", "{\"name\":\"Norte\"}").expectStatus().isOk()
			.expectBody()
			.jsonPath("$.name").isEqualTo("Norte");
	}

	@Test
	void managesProducts() {
		when(products.add(F, B, "Latte", 5)).thenReturn(Mono.just(product("Latte", 5)));
		when(products.changeStock(F, B, P, 9)).thenReturn(Mono.just(product("Latte", 9)));
		when(products.rename(F, B, P, "Mocca")).thenReturn(Mono.just(product("Mocca", 9)));
		when(products.remove(F, B, P)).thenReturn(Mono.empty());

		send(HttpMethod.POST, PRODUCTS, "{\"name\":\"Latte\",\"stock\":5}").expectStatus().isCreated()
			.expectBody()
			.jsonPath("$.id").isEqualTo(P.toString())
			.jsonPath("$.branchId").isEqualTo(B.toString())
			.jsonPath("$.stock").isEqualTo(5);
		send(HttpMethod.PATCH, PRODUCTS + "/" + P + "/stock", "{\"stock\":9}").expectStatus().isOk()
			.expectBody()
			.jsonPath("$.stock").isEqualTo(9);
		send(HttpMethod.PATCH, PRODUCTS + "/" + P + "/name", "{\"name\":\"Mocca\"}").expectStatus().isOk()
			.expectBody()
			.jsonPath("$.name").isEqualTo("Mocca");
		client.delete().uri(PRODUCTS + "/" + P).exchange().expectStatus().isNoContent().expectBody().isEmpty();
	}

	@Test
	void returnsTopStockWithDefaultPageAndTotalHeader() {
		var top = new TopStockProduct(B, "Centro", P, "Latte", 9);
		when(franchises.findTopStockProducts(F, 0, 20)).thenReturn(Mono.just(new PageResult<>(List.of(top), 7)));

		client.get().uri("/api/franchises/" + F + "/top-stock-products").exchange()
			.expectStatus().isOk()
			.expectHeader().valueEquals("X-Total-Count", "7")
			.expectBody()
			.jsonPath("$.length()").isEqualTo(1)
			.jsonPath("$[0].productName").isEqualTo("Latte")
			.jsonPath("$[0].branchName").isEqualTo("Centro");
	}

	@Test
	void rejectsInvalidPagination() {
		client.get().uri("/api/franchises/" + F + "/top-stock-products?page=-1&size=101").exchange()
			.expectStatus().isBadRequest()
			.expectBody()
			.jsonPath("$.errors.page").exists()
			.jsonPath("$.errors.size").exists();
		verifyNoInteractions(franchises);
	}

	@Test
	void rejectsInvalidBodies() {
		send(HttpMethod.POST, PRODUCTS, "{\"name\":\"\",\"stock\":-1}").expectStatus().isBadRequest()
			.expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
			.expectBody()
			.jsonPath("$.errors.name").isEqualTo("El nombre es obligatorio")
			.jsonPath("$.errors.stock").isEqualTo("El stock no puede ser negativo");
		send(HttpMethod.POST, PRODUCTS, "{\"name\":\"Latte\"}").expectStatus().isBadRequest();
		send(HttpMethod.POST, PRODUCTS, "{\"name\":\"Latte\",\"stock\":5.7}").expectStatus().isBadRequest();
		send(HttpMethod.POST, PRODUCTS, "{malo").expectStatus().isBadRequest();
		send(HttpMethod.PATCH, "/api/franchises/abc/name", "{\"name\":\"X\"}").expectStatus().isBadRequest();
		verifyNoInteractions(franchises, products);
	}

	@Test
	void translatesDomainErrors() {
		when(branches.add(F, "Centro")).thenReturn(Mono.error(DuplicateNameException.branch()));
		when(products.remove(F, B, P)).thenReturn(Mono.error(NotFoundException.product(B, P)));

		send(HttpMethod.POST, BRANCHES, "{\"name\":\"Centro\"}").expectStatus().isEqualTo(HttpStatus.CONFLICT)
			.expectBody()
			.jsonPath("$.detail").isEqualTo("Ya existe una sucursal con ese nombre en la franquicia");
		client.delete().uri(PRODUCTS + "/" + P).exchange().expectStatus().isNotFound();
	}

	@Test
	void hidesDetailsOfUnexpectedErrors() {
		when(franchises.create("Café")).thenReturn(Mono.error(new IllegalStateException("detalle interno")));

		send(HttpMethod.POST, "/api/franchises", "{\"name\":\"Café\"}").expectStatus().is5xxServerError()
			.expectBody()
			.jsonPath("$.detail").isEqualTo("Ocurrió un error inesperado");
	}

	private WebTestClient.ResponseSpec send(HttpMethod method, String uri, String json) {
		return client.method(method).uri(uri).contentType(MediaType.APPLICATION_JSON).bodyValue(json).exchange();
	}

	private static Product product(String name, int stock) {
		return new Product(P, B, new Name(name), new Stock(stock));
	}

}
