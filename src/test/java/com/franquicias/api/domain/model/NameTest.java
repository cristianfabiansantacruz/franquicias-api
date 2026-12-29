package com.franquicias.api.domain.model;

import com.franquicias.api.domain.exception.InvalidDataException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NameTest {

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", "   " })
	void rejectsMissingName(String value) {
		assertThatThrownBy(() -> new Name(value)).isInstanceOf(InvalidDataException.class);
	}

	@Test
	void removesSurroundingSpaces() {
		assertThat(new Name("  Centro ").value()).isEqualTo("Centro");
	}

	@Test
	void enforcesMaximumLength() {
		assertThat(new Name("a".repeat(Name.MAX_LENGTH)).value()).hasSize(Name.MAX_LENGTH);
		assertThatThrownBy(() -> new Name("a".repeat(Name.MAX_LENGTH + 1))).isInstanceOf(InvalidDataException.class);
	}

}
