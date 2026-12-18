package dev.bluestep.global.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.stream.Collectors;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.aitenantconfig.AiTenantConfigRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * 6.60.0's {@code maxTokens} on {@link AiTenantConfigRequest}, run through a real Bean Validation
 * provider: absent and any positive value pass (there is no upper bound), zero and a negative value
 * are refused on that component alone.
 */
class AiTenantConfigRequestValidationTest {

	private static final Validator VALIDATOR = validator();

	private static Validator validator() {
		try (ValidatorFactory factory = Validation.byDefaultProvider().configure()
				.messageInterpolator(new ParameterMessageInterpolator())
				.buildValidatorFactory()) {
			return factory.getValidator();
		}
	}

	private static Set<String> violatedPaths(final @Nullable Integer maxTokens) {
		AiTenantConfigRequest request =
				new AiTenantConfigRequest("acme", null, null, null, null, 5, null, null, null, maxTokens);
		return VALIDATOR.validate(request).stream()
				.map(ConstraintViolation::getPropertyPath)
				.map(Object::toString)
				.collect(Collectors.toUnmodifiableSet());
	}

	@Test
	void anAbsentOrPositiveCeilingPasses() {
		assertEquals(Set.of(), violatedPaths(null));
		assertEquals(Set.of(), violatedPaths(1));
		assertEquals(Set.of(), violatedPaths(Integer.MAX_VALUE));
	}

	@Test
	void aZeroOrNegativeCeilingIsRefused() {
		assertEquals(Set.of("maxTokens"), violatedPaths(0));
		assertEquals(Set.of("maxTokens"), violatedPaths(-1));
	}
}
