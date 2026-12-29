package com.franquicias.api.infrastructure.persistence.repository;

import java.util.UUID;

import com.franquicias.api.domain.exception.DuplicateNameException;
import com.franquicias.api.domain.model.Branch;
import com.franquicias.api.domain.model.Franchise;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.model.Product;
import com.franquicias.api.domain.model.Stock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Los repositorios convierten el error de índice único en una excepción del dominio. */
@ExtendWith(MockitoExtension.class)
class DuplicateNameTranslationTest {

	private static final UUID ID = UUID.randomUUID();

	private static final Name NAME = new Name("Centro");

	private static final DuplicateKeyException DUPLICATE = new DuplicateKeyException("índice único");

	@Mock
	R2dbcEntityTemplate template;

	@Mock
	FranchiseR2dbcRepository franchises;

	@Mock
	BranchR2dbcRepository branches;

	@Mock
	ProductR2dbcRepository products;

	@Test
	void franchise() {
		var repository = new FranchiseRepositoryImpl(franchises, template);
		when(template.insert(any(Object.class))).thenReturn(Mono.error(DUPLICATE));
		when(franchises.updateName(ID, "Centro")).thenReturn(Mono.error(DUPLICATE));

		StepVerifier.create(repository.insert(Franchise.create(NAME))).verifyError(DuplicateNameException.class);
		StepVerifier.create(repository.updateName(ID, NAME)).verifyError(DuplicateNameException.class);
	}

	@Test
	void branch() {
		var repository = new BranchRepositoryImpl(branches, template);
		when(template.insert(any(Object.class))).thenReturn(Mono.error(DUPLICATE));
		when(branches.updateName(ID, ID, "Centro")).thenReturn(Mono.error(DUPLICATE));

		StepVerifier.create(repository.insert(Branch.create(ID, NAME))).verifyError(DuplicateNameException.class);
		StepVerifier.create(repository.updateName(ID, ID, NAME)).verifyError(DuplicateNameException.class);
	}

	@Test
	void product() {
		var repository = new ProductRepositoryImpl(products, template);
		when(template.insert(any(Object.class))).thenReturn(Mono.error(DUPLICATE));
		when(products.updateName(ID, ID, ID, "Centro")).thenReturn(Mono.error(DUPLICATE));

		StepVerifier.create(repository.insert(Product.create(ID, NAME, new Stock(1))))
			.verifyError(DuplicateNameException.class);
		StepVerifier.create(repository.updateName(ID, ID, ID, NAME)).verifyError(DuplicateNameException.class);
	}

}
