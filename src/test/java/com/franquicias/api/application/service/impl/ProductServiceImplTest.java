package com.franquicias.api.application.service.impl;

import java.util.UUID;

import com.franquicias.api.domain.exception.InvalidDataException;
import com.franquicias.api.domain.exception.NotFoundException;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.model.Product;
import com.franquicias.api.domain.model.Stock;
import com.franquicias.api.domain.repository.BranchRepository;
import com.franquicias.api.domain.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

	private static final UUID FRANCHISE = UUID.randomUUID();

	private static final UUID BRANCH = UUID.randomUUID();

	private static final UUID ID = UUID.randomUUID();

	@Mock
	BranchRepository branches;

	@Mock
	ProductRepository products;

	@InjectMocks
	ProductServiceImpl service;

	@Test
	void addsProductToExistingBranch() {
		when(branches.exists(FRANCHISE, BRANCH)).thenReturn(Mono.just(true));
		when(products.insert(any())).thenAnswer(call -> Mono.just(call.getArgument(0)));

		StepVerifier.create(service.add(FRANCHISE, BRANCH, "Espresso", 5)).assertNext(product -> {
			assertThat(product.id()).isNotNull();
			assertThat(product.branchId()).isEqualTo(BRANCH);
			assertThat(product.name()).isEqualTo(new Name("Espresso"));
			assertThat(product.stock()).isEqualTo(new Stock(5));
		}).verifyComplete();
	}

	@Test
	void doesNotAddProductToMissingBranch() {
		when(branches.exists(FRANCHISE, BRANCH)).thenReturn(Mono.just(false));

		StepVerifier.create(service.add(FRANCHISE, BRANCH, "Espresso", 5)).verifyError(NotFoundException.class);
		verifyNoInteractions(products);
	}

	@Test
	void negativeStockNeverReachesTheRepositories() {
		StepVerifier.create(service.add(FRANCHISE, BRANCH, "Espresso", -1)).verifyError(InvalidDataException.class);
		StepVerifier.create(service.changeStock(FRANCHISE, BRANCH, ID, -1)).verifyError(InvalidDataException.class);

		verifyNoInteractions(branches, products);
	}

	@Test
	void removesProduct() {
		when(products.delete(FRANCHISE, BRANCH, ID)).thenReturn(Mono.just(true));

		StepVerifier.create(service.remove(FRANCHISE, BRANCH, ID)).verifyComplete();
	}

	@Test
	void removingMissingProductFails() {
		when(products.delete(FRANCHISE, BRANCH, ID)).thenReturn(Mono.just(false));

		StepVerifier.create(service.remove(FRANCHISE, BRANCH, ID)).verifyError(NotFoundException.class);
	}

	@Test
	void changesStock() {
		var updated = new Product(ID, BRANCH, new Name("Espresso"), new Stock(9));
		when(products.updateStock(FRANCHISE, BRANCH, ID, new Stock(9))).thenReturn(Mono.just(updated));

		StepVerifier.create(service.changeStock(FRANCHISE, BRANCH, ID, 9)).expectNext(updated).verifyComplete();
	}

	@Test
	void changingStockOfMissingProductFails() {
		when(products.updateStock(FRANCHISE, BRANCH, ID, new Stock(9))).thenReturn(Mono.empty());

		StepVerifier.create(service.changeStock(FRANCHISE, BRANCH, ID, 9)).verifyError(NotFoundException.class);
	}

	@Test
	void renamesProduct() {
		var renamed = new Product(ID, BRANCH, new Name("Latte"), new Stock(5));
		when(products.updateName(FRANCHISE, BRANCH, ID, new Name("Latte"))).thenReturn(Mono.just(renamed));

		StepVerifier.create(service.rename(FRANCHISE, BRANCH, ID, "Latte")).expectNext(renamed).verifyComplete();
	}

	@Test
	void renamingMissingProductFails() {
		when(products.updateName(FRANCHISE, BRANCH, ID, new Name("Latte"))).thenReturn(Mono.empty());

		StepVerifier.create(service.rename(FRANCHISE, BRANCH, ID, "Latte")).verifyError(NotFoundException.class);
	}

}
