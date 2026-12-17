package dev.bluestep.rollout;

import static dev.bluestep.rollout.RolloutFixtures.EXPIRES;
import static dev.bluestep.rollout.RolloutFixtures.ISSUED;
import static dev.bluestep.rollout.RolloutFixtures.REPO;
import static dev.bluestep.rollout.RolloutFixtures.claims;
import static dev.bluestep.rollout.RolloutFixtures.systemRead;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.rollout.RolloutCall.OfPackage;
import dev.bluestep.rollout.RolloutCall.PackageOperation;

@DisplayName("the gateway's system read claim and its canonical encoding")
class SystemReadClaimsTest {

	private static final String CANONICAL = """
			b6p-package-rollout-system-read/1
			operation=consumers
			repo=b6p-audit-api-v2
			issued=1796925600
			expires=1796926200
			""";

	@Test
	@DisplayName("encodes to the one canonical form, naming no pusher and no token, and decodes back to an equal claim")
	void roundTrip() {
		byte[] encoded = systemRead().encode();
		assertThat(new String(encoded, StandardCharsets.UTF_8)).isEqualTo(CANONICAL).doesNotContain("pusher=", "token=",
				"tenant=", "set=", "commit=", "pending=");
		assertThat(SystemReadClaims.decode(encoded)).isEqualTo(systemRead());
	}

	@Test
	@DisplayName("instants are truncated to whole seconds, and an expiry not after the issue is refused")
	void truncatesAndRefusesIncoherent() {
		SystemReadClaims withMillis = new SystemReadClaims(REPO, ISSUED.plusMillis(999), EXPIRES.plusNanos(1));
		assertThat(withMillis).isEqualTo(systemRead());
		assertThatThrownBy(() -> new SystemReadClaims(REPO, ISSUED, ISSUED)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("a verifier from before 1.1.0 refuses it: the pusher's decoder does not read it as their claims")
	void anOlderDecoderRefusesIt() {
		// 1.0.0 decoded every verified payload with RolloutClaims.decode; that is still what it does with this one.
		assertThatThrownBy(() -> RolloutClaims.decode(systemRead().encode())).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("format");
	}

	@Test
	@DisplayName("a pusher's claims are never read as a system read claim, the consumer scan's included")
	void aPushersClaimsAreNotOfThisKind() {
		RolloutClaims consumers = RolloutFixtures.claims(new OfPackage(PackageOperation.CONSUMERS));
		for (RolloutClaims pushers : List.of(claims(), consumers)) {
			assertThat(SystemReadClaims.isOfThisKind(pushers.encode())).isFalse();
			assertThatThrownBy(() -> SystemReadClaims.decode(pushers.encode()))
					.isInstanceOf(IllegalArgumentException.class);
		}
		assertThat(SystemReadClaims.isOfThisKind(systemRead().encode())).isTrue();
	}

	@Test
	@DisplayName("decoding is strict: another operation, another format, a line out of place, missing, extra or "
			+ "malformed is refused")
	void decodeIsStrict() {
		for (String broken : List.of(
				CANONICAL.replace("system-read/1", "system-read/2"),
				CANONICAL.replace("operation=consumers", "operation=check"),
				CANONICAL.replace("operation=consumers", "operation=apply"),
				CANONICAL.replace("operation=consumers", "operation=consumers "),
				CANONICAL.replace("operation=consumers\n", ""),
				CANONICAL.replace("operation=consumers\nrepo=b6p-audit-api-v2\n", "repo=b6p-audit-api-v2\n"
						+ "operation=consumers\n"),
				CANONICAL.substring(0, CANONICAL.length() - 1),
				CANONICAL + "pusher=222222:-4242\n",
				CANONICAL + "\n",
				CANONICAL.replace("repo=b6p-audit-api-v2\n", "repo=b6p-audit-api-v2\nrepo=b6p-audit-api-v2\n"),
				CANONICAL.replace("repo=b6p-audit-api-v2", "repo=B6P-Audit"),
				CANONICAL.replace("issued=1796925600", "issued=+1796925600"),
				CANONICAL.replace("expires=1796926200", "expires=1796925600"),
				CANONICAL.replace("\n", "\r\n"))) {
			assertThatThrownBy(() -> SystemReadClaims.decode(broken.getBytes(StandardCharsets.UTF_8)))
					.as(broken).isInstanceOf(IllegalArgumentException.class);
		}
		assertThatThrownBy(() -> SystemReadClaims.decode(new byte[SystemReadClaims.MAX_ENCODED_BYTES + 1]))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
