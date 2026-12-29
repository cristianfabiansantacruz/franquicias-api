package com.franquicias.api.application.service.impl;

import java.util.UUID;

import com.franquicias.api.domain.exception.InvalidDataException;
import com.franquicias.api.domain.exception.NotFoundException;
import com.franquicias.api.domain.model.Branch;
import com.franquicias.api.domain.model.Name;
import com.franquicias.api.domain.repository.BranchRepository;
import com.franquicias.api.domain.repository.FranchiseRepository;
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
class BranchServiceImplTest {

	private static final UUID FRANCHISE = UUID.randomUUID();

	private static final UUID ID = UUID.randomUUID();

	@Mock
	FranchiseRepository franchises;

	@Mock
	BranchRepository branches;

	@InjectMocks
	BranchServiceImpl service;

	@Test
	void addsBranchToExistingFranchise() {
		when(franchises.exists(FRANCHISE)).thenReturn(Mono.just(true));
		when(branches.insert(any())).thenAnswer(call -> Mono.just(call.getArgument(0)));

		StepVerifier.create(service.add(FRANCHISE, "Centro")).assertNext(branch -> {
			assertThat(branch.id()).isNotNull();
			assertThat(branch.franchiseId()).isEqualTo(FRANCHISE);
			assertThat(branch.name()).isEqualTo(new Name("Centro"));
		}).verifyComplete();
	}

	@Test
	void doesNotAddBranchToMissingFranchise() {
		when(franchises.exists(FRANCHISE)).thenReturn(Mono.just(false));

		StepVerifier.create(service.add(FRANCHISE, "Centro")).verifyError(NotFoundException.class);
		verifyNoInteractions(branches);
	}

	@Test
	void invalidNameNeverReachesTheRepositories() {
		StepVerifier.create(service.add(FRANCHISE, "")).verifyError(InvalidDataException.class);

		verifyNoInteractions(franchises, branches);
	}

	@Test
	void renamesBranch() {
		var renamed = new Branch(ID, FRANCHISE, new Name("Norte"));
		when(branches.updateName(FRANCHISE, ID, new Name("Norte"))).thenReturn(Mono.just(renamed));

		StepVerifier.create(service.rename(FRANCHISE, ID, "Norte")).expectNext(renamed).verifyComplete();
	}

	@Test
	void renamingMissingBranchFails() {
		when(branches.updateName(FRANCHISE, ID, new Name("Norte"))).thenReturn(Mono.empty());

		StepVerifier.create(service.rename(FRANCHISE, ID, "Norte")).verifyError(NotFoundException.class);
	}

}
