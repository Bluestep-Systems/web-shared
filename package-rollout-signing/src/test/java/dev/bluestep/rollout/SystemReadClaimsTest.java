package dev.bluestep.rollout;

import static dev.bluestep.rollout.RolloutFixtures.EXPIRES;
import static dev.bluestep.rollout.RolloutFixtures.ISSUED;
import static dev.bluestep.rollout.RolloutFixtures.NONCE;
import static dev.bluestep.rollout.RolloutFixtures.REPO;
import static dev.bluestep.rollout.RolloutFixtures.claims;
import static dev.bluestep.rollout.RolloutFixtures.systemRead;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.rollout.RolloutCall.OfPackage;
import dev.bluestep.rollout.RolloutCall.PackageOperation;

@DisplayName("the gateway's system read claim and its canonical encoding")
class SystemReadClaimsTest {

	private static final String CANONICAL = """
			b6p-package-rollout-system-read/2
			operation=consumers
			repo=b6p-audit-api-v2
			nonce=q83vEjRWeJCrze8SNFZ4kA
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
		SystemReadClaims withMillis = new SystemReadClaims(REPO, NONCE, ISSUED.plusMillis(999), EXPIRES.plusNanos(1));
		assertThat(withMillis).isEqualTo(systemRead());
		assertThatThrownBy(() -> new SystemReadClaims(REPO, NONCE, ISSUED, ISSUED))
				.isInstanceOf(IllegalArgumentException.class);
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
				CANONICAL.replace("system-read/2", "system-read/3"),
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

	@Test
	@DisplayName("two claims issued for the same package in the same second are unlike: their nonces differ, and so do "
			+ "their encodings")
	void twoClaimsInOneSecondDiffer() {
		SystemReadClaims first = SystemReadClaims.issue(REPO, ISSUED, EXPIRES);
		SystemReadClaims second = SystemReadClaims.issue(REPO, ISSUED, EXPIRES);
		assertThat(first.repo()).isEqualTo(second.repo());
		assertThat(first.issuedAt()).isEqualTo(second.issuedAt());
		assertThat(first.nonce()).isNotEqualTo(second.nonce());
		assertThat(first).isNotEqualTo(second);
		assertThat(first.encode()).isNotEqualTo(second.encode());
		assertThat(SystemReadClaims.decode(first.encode())).isEqualTo(first);
	}

	@Test
	@DisplayName("a fresh nonce is 128 bits in the one base64url spelling of them")
	void aFreshNonceIsWellFormed() {
		SystemReadNonce nonce = SystemReadNonce.random();
		assertThat(nonce.value()).hasSize(SystemReadNonce.LENGTH).matches("^[A-Za-z0-9_-]{22}$");
		assertThat(Base64.getUrlDecoder().decode(nonce.value())).hasSize(SystemReadNonce.BYTES);
	}

	@Test
	@DisplayName("a nonce that is not the one spelling of 16 bytes is refused")
	void aMalformedNonceIsRefused() {
		for (String broken : List.of("", "q83vEjRWeJCrze8SNFZ4k", "q83vEjRWeJCrze8SNFZ4kAA", "q83vEjRWeJCrze8SNFZ4kB",
				"q83vEjRWeJCrze8SNFZ4k=", "q83vEjRWeJCrze8SNFZ4k+", "q83vEjRWeJCrze8SNFZ4k/", "q83vEjRWeJCrze8SNFZ4k ",
				"q83vEjRWeJCrze8SNFZ4kA==")) {
			assertThatThrownBy(() -> new SystemReadNonce(broken)).as(broken).isInstanceOf(IllegalArgumentException.class);
		}
	}

	@Test
	@DisplayName("a claim with its nonce missing, empty, malformed, repeated or out of place is refused")
	void aClaimWithoutAWellFormedNonceIsRefused() {
		String nonceLine = "nonce=q83vEjRWeJCrze8SNFZ4kA\n";
		for (String broken : List.of(
				CANONICAL.replace(nonceLine, ""),
				CANONICAL.replace(nonceLine, "nonce=\n"),
				CANONICAL.replace(nonceLine, "nonce=q83vEjRWeJCrze8SNFZ4k\n"),
				CANONICAL.replace(nonceLine, "nonce=q83vEjRWeJCrze8SNFZ4kB\n"),
				CANONICAL.replace(nonceLine, "nonce=q83vEjRWeJCrze8SNFZ4kA==\n"),
				CANONICAL.replace(nonceLine, "nonce= q83vEjRWeJCrze8SNFZ4kA\n"),
				CANONICAL.replace(nonceLine, "nonce=q83vEjRWeJCrze8SNFZ4k+\n"),
				CANONICAL.replace(nonceLine, nonceLine + nonceLine),
				CANONICAL.replace(nonceLine, "").replace("expires=1796926200\n", "expires=1796926200\n" + nonceLine),
				CANONICAL.replace(nonceLine, "").replace("repo=", nonceLine + "repo="))) {
			assertThatThrownBy(() -> SystemReadClaims.decode(broken.getBytes(StandardCharsets.UTF_8)))
					.as(broken).isInstanceOf(IllegalArgumentException.class);
		}
	}

	@Test
	@DisplayName("1.1.0's format, the same claim without a nonce, is not read: not this kind, and refused by both "
			+ "decoders")
	void theOlderFormatIsRefused() {
		String older = CANONICAL.replace("system-read/2", "system-read/1").replace("nonce=q83vEjRWeJCrze8SNFZ4kA\n", "");
		byte[] bytes = older.getBytes(StandardCharsets.UTF_8);
		assertThat(SystemReadClaims.isOfThisKind(bytes)).isFalse();
		assertThatThrownBy(() -> SystemReadClaims.decode(bytes)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> RolloutClaims.decode(bytes)).isInstanceOf(IllegalArgumentException.class);
	}
}
