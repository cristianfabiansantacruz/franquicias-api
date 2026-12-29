package com.franquicias.api.application.service.impl;

import java.util.List;
import java.util.UUID;

import com.franquicias.api.domain.exception.DuplicateNameException;
import com.franquicias.api.domain.exception.InvalidDataException;
import com.franquicias.api.domain.exception.NotFoundException;
import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.model.PageResult;
import com.franquicias.api.domain.model.TopStockProduct;
import com.franquicias.api.domain.repository.FranchiseRepository;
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
class FranchiseServiceImplTest {

	private static final UUID ID = UUID.randomUUID();

	@Mock
	FranchiseRepository franchises;

	@Mock
	ProductRepository products;

	@InjectMocks
	FranchiseServiceImpl service;

	@Test
	void createsFranchiseWithGeneratedId() {
		when(franchises.insert(any())).thenAnswer(call -> Mono.just(call.getArgument(0)));

		StepVerifier.create(service.create(" Café Andino ")).assertNext(franchise -> {
			assertThat(franchise.id()).isNotNull();
			assertThat(franchise.name()).isEqualTo(new Name("Café Andino"));
		}).verifyComplete();
	}

	@Test
	void invalidNameNeverReachesTheRepository() {
		StepVerifier.create(service.create(" ")).verifyError(InvalidDataException.class);
		StepVerifier.create(service.rename(ID, " ")).verifyError(InvalidDataException.class);

		verifyNoInteractions(franchises);
	}

	@Test
	void propagatesDuplicateName() {
		when(franchises.insert(any())).thenReturn(Mono.error(DuplicateNameException.franchise()));

		StepVerifier.create(service.create("Café Andino")).verifyError(DuplicateNameException.class);
	}

	@Test
	void renamesFranchise() {
		var renamed = new Franchise(ID, new Name("Nuevo"));
		when(franchises.updateName(ID, new Name("Nuevo"))).thenReturn(Mono.just(renamed));

		StepVerifier.create(service.rename(ID, "Nuevo")).expectNext(renamed).verifyComplete();
	}

	@Test
	void renamingMissingFranchiseFails() {
		when(franchises.updateName(ID, new Name("Nuevo"))).thenReturn(Mono.empty());

		StepVerifier.create(service.rename(ID, "Nuevo")).verifyError(NotFoundException.class);
	}

	@Test
	void returnsRequestedPageOfTopStockProducts() {
		var page = new PageResult<>(
				List.of(new TopStockProduct(UUID.randomUUID(), "Centro", UUID.randomUUID(), "Espresso", 50)), 3);
		when(franchises.exists(ID)).thenReturn(Mono.just(true));
		when(products.findTopStock(ID, 1, 2)).thenReturn(Mono.just(page));

		StepVerifier.create(service.findTopStockProducts(ID, 1, 2)).expectNext(page).verifyComplete();
	}

	@Test
	void topStockOfMissingFranchiseFails() {
		when(franchises.exists(ID)).thenReturn(Mono.just(false));

		StepVerifier.create(service.findTopStockProducts(ID, 0, 20)).verifyError(NotFoundException.class);
		verifyNoInteractions(products);
	}

}
