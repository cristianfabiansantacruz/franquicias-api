package com.franquicias.api.domain.model;

import com.franquicias.api.domain.exception.InvalidDataException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StockTest {

	@Test
	void acceptsZero() {
		assertThat(new Stock(0).value()).isZero();
	}

	@Test
	void rejectsNegative() {
		assertThatThrownBy(() -> new Stock(-1)).isInstanceOf(InvalidDataException.class);
	}

}
