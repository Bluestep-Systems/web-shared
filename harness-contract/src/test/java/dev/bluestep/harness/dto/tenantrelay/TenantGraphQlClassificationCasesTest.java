package dev.bluestep.harness.dto.tenantrelay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import dev.bluestep.harness.testing.TenantGraphQlClassificationCases;
import dev.bluestep.harness.testing.TenantGraphQlClassificationCases.Case;
import dev.bluestep.harness.testing.TenantGraphQlClassificationCases.Expected;
import dev.bluestep.harness.testing.TenantGraphQlClassificationCases.Reason;

/**
 * The shared classification cases are well formed: unique names, every outcome and every reason shown, and each
 * document one a call could carry by size. Whether a side classifies them right is each side's own test.
 */
class TenantGraphQlClassificationCasesTest {

	@Test
	void theCasesAreWellFormedAndCoverEveryOutcome() {
		final Set<String> names = new HashSet<>();
		final Set<Expected> outcomes = new HashSet<>();
		final Set<Reason> reasons = new HashSet<>();
		for (final Case c : TenantGraphQlClassificationCases.CASES) {
			assertThat(names.add(c.name())).as(c.name()).isTrue();
			outcomes.add(c.expected());
			reasons.addAll(c.reason());
			c.operationName().forEach(name -> assertThat(name).matches(HarnessTenantGraphQlRequest.NAME_PATTERN));
			c.mutationField().forEach(name -> assertThat(name).matches(HarnessTenantGraphQlRequest.NAME_PATTERN));
			assertThat(c.document().getBytes(java.nio.charset.StandardCharsets.UTF_8).length)
				.isLessThanOrEqualTo(HarnessTenantGraphQlRequest.MAX_QUERY_BYTES);
		}
		assertThat(outcomes).containsExactlyInAnyOrder(Expected.values());
		assertThat(reasons).containsExactlyInAnyOrder(Reason.values());
	}
}
