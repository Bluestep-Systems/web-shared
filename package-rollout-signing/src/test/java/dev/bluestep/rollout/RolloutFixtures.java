package dev.bluestep.rollout;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import dev.bluestep.harness.dto.packagerollout.HarnessPackageName;
import dev.bluestep.harness.dto.packagerollout.HarnessPackageTag;
import dev.bluestep.harness.dto.packagerollout.HarnessPackageTagAt;
import dev.bluestep.harness.dto.packagerollout.HarnessRolloutId;
import dev.bluestep.harness.dto.packagerollout.HarnessSetName;

/** Claims and keys the module's tests share. Every value is fictional. */
final class RolloutFixtures {

	static final GlobalUserKey PUSHER = new GlobalUserKey(222_222L, -4242L);
	static final PusherTokenHash TOKEN = new PusherTokenHash("ab".repeat(64));
	static final HarnessPackageName REPO = new HarnessPackageName("b6p-audit-api-v2");
	static final HarnessCommitSha COMMIT = new HarnessCommitSha("c".repeat(40));
	static final HarnessPackageTagAt TAG_020 = new HarnessPackageTagAt(new HarnessPackageTag("v0.2.0"), COMMIT);
	static final HarnessPackageTagAt TAG_015 = new HarnessPackageTagAt(new HarnessPackageTag("v0.1.5"),
			new HarnessCommitSha("b".repeat(40)));
	static final RolloutTenant TENANT = new RolloutTenant("U9000000000001");
	static final HarnessSetName SET_MAIN = new HarnessSetName("main");
	static final HarnessSetName SET_STAGING = new HarnessSetName("staging = second");
	/** An apply to two named sets: what most tests sign. */
	static final RolloutCall CALL = new RolloutCall.InTenant(RolloutCall.TenantOperation.APPLY, TENANT,
			List.of(SET_STAGING, SET_MAIN));
	static final HarnessRolloutId PENDING = new HarnessRolloutId("push-7f3a9c");
	static final Instant ISSUED = Instant.parse("2026-12-10T18:00:00Z");
	static final Instant EXPIRES = ISSUED.plusSeconds(600);
	/** A system read claim's nonce: 16 fixed bytes, the one spelling of them. */
	static final SystemReadNonce NONCE = new SystemReadNonce("q83vEjRWeJCrze8SNFZ4kA");

	static final String KEY_A = "a-test-rollout-signing-key-of-forty-bytes";
	static final String KEY_B = "b-test-rollout-signing-key-of-forty-bytes";

	private RolloutFixtures() {
	}

	static RolloutClaims claims() {
		return claims(CALL);
	}

	static RolloutClaims claims(RolloutCall call) {
		return new RolloutClaims(call, PUSHER, TOKEN, REPO, COMMIT, List.of(TAG_020, TAG_015), PENDING, ISSUED, EXPIRES);
	}

	/**
	 * The system read claim for the consumers of {@link #REPO}, with {@link #NONCE}, issued and expiring as
	 * {@link #claims()}.
	 */
	static SystemReadClaims systemRead() {
		return new SystemReadClaims(REPO, NONCE, ISSUED, EXPIRES);
	}

	static RolloutSigningKeys keys(String secret) {
		return RolloutSigningKeys.parse(Optional.of(secret)).orElseThrow();
	}
}
