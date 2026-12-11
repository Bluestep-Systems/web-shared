package dev.bluestep.rollout;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("the signing keys a secret holds")
class RolloutSigningKeysTest {

	private static final String KEY = "k".repeat(RolloutSigningKeys.MIN_KEY_BYTES);

	@Test
	@DisplayName("one key, or two separated by a comma (surrounding spaces ignored), the first signing")
	void parsesOneOrTwo() {
		assertThat(RolloutSigningKeys.parse(Optional.of(KEY)).orElseThrow().count()).isEqualTo(1);
		assertThat(RolloutSigningKeys.parse(Optional.of(KEY + " , " + "j".repeat(40))).orElseThrow().count())
				.isEqualTo(2);
	}

	@Test
	@DisplayName("fails closed: absent, blank, an empty entry, a short key or more than two keys hold no keys at all")
	void failsClosed() {
		assertThat(RolloutSigningKeys.parse(Optional.empty())).isEmpty();
		assertThat(RolloutSigningKeys.parse(Optional.of("  "))).isEmpty();
		assertThat(RolloutSigningKeys.parse(Optional.of(KEY + ","))).isEmpty();
		assertThat(RolloutSigningKeys.parse(Optional.of("k".repeat(RolloutSigningKeys.MIN_KEY_BYTES - 1)))).isEmpty();
		assertThat(RolloutSigningKeys.parse(Optional.of(KEY + "," + "short"))).isEmpty();
		assertThat(RolloutSigningKeys.parse(Optional.of(KEY + "," + KEY + "," + KEY))).isEmpty();
	}

	@Test
	@DisplayName("toString names how many keys, never a key")
	void redacted() {
		assertThat(RolloutSigningKeys.parse(Optional.of(KEY)).orElseThrow().toString()).doesNotContain("kkkk");
	}
}
