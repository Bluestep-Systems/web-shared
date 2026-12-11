package dev.bluestep.rollout;

import static dev.bluestep.rollout.RolloutFixtures.CALL;
import static dev.bluestep.rollout.RolloutFixtures.COMMIT;
import static dev.bluestep.rollout.RolloutFixtures.EXPIRES;
import static dev.bluestep.rollout.RolloutFixtures.ISSUED;
import static dev.bluestep.rollout.RolloutFixtures.PENDING;
import static dev.bluestep.rollout.RolloutFixtures.PUSHER;
import static dev.bluestep.rollout.RolloutFixtures.REPO;
import static dev.bluestep.rollout.RolloutFixtures.SET_MAIN;
import static dev.bluestep.rollout.RolloutFixtures.SET_STAGING;
import static dev.bluestep.rollout.RolloutFixtures.TAG_015;
import static dev.bluestep.rollout.RolloutFixtures.TAG_020;
import static dev.bluestep.rollout.RolloutFixtures.TENANT;
import static dev.bluestep.rollout.RolloutFixtures.TOKEN;
import static dev.bluestep.rollout.RolloutFixtures.claims;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import dev.bluestep.harness.dto.packagerollout.HarnessPackageTag;
import dev.bluestep.harness.dto.packagerollout.HarnessPackageTagAt;
import dev.bluestep.harness.dto.packagerollout.HarnessSetName;
import dev.bluestep.rollout.RolloutCall.InTenant;
import dev.bluestep.rollout.RolloutCall.OfPackage;
import dev.bluestep.rollout.RolloutCall.PackageOperation;
import dev.bluestep.rollout.RolloutCall.TenantOperation;

@DisplayName("the rollout's signed claims and their canonical encoding")
class RolloutClaimsTest {

	private static final String CANONICAL = """
			b6p-package-rollout-claims/1
			operation=apply
			tenant=U9000000000001
			set=main
			set=staging = second
			pusher=222222:-4242
			token=%s
			repo=b6p-audit-api-v2
			commit=cccccccccccccccccccccccccccccccccccccccc
			tag=v0.1.5 bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			tag=v0.2.0 cccccccccccccccccccccccccccccccccccccccc
			pending=push-7f3a9c
			issued=1796925600
			expires=1796926200
			""".formatted("ab".repeat(64));

	@Test
	@DisplayName("encodes to the one canonical form, tags ascending, and decodes back to equal claims")
	void roundTrip() {
		byte[] encoded = claims().encode();
		assertThat(new String(encoded, StandardCharsets.UTF_8)).isEqualTo(CANONICAL);
		assertThat(RolloutClaims.decode(encoded)).isEqualTo(claims());
		assertThat(claims().tags()).containsExactly(TAG_015, TAG_020);
	}

	@Test
	@DisplayName("instants are truncated to whole seconds, so claims and encoding are one-to-one")
	void truncatesToSeconds() {
		RolloutClaims withMillis = new RolloutClaims(CALL, PUSHER, TOKEN, REPO, COMMIT, List.of(), PENDING,
				ISSUED.plusMillis(999), EXPIRES.plusNanos(1));
		assertThat(withMillis.issuedAt()).isEqualTo(ISSUED);
		assertThat(RolloutClaims.decode(withMillis.encode())).isEqualTo(withMillis);
	}

	@Test
	@DisplayName("the pusher is a global user's key, and the harness names them by the magnitude of its seqnum")
	void pusher() {
		assertThat(claims().actingUser()).isEqualTo(new HarnessActingUser(222_222L, 4242L));
		assertThatThrownBy(() -> new RolloutClaims(CALL, new GlobalUserKey(222_222L, 4242L), TOKEN, REPO, COMMIT, List.of(),
				PENDING, ISSUED, EXPIRES)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new RolloutClaims(CALL, new GlobalUserKey(7000L, -4242L), TOKEN, REPO, COMMIT, List.of(),
				PENDING, ISSUED, EXPIRES)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("refuses a tag named twice and an expiry not after the issue")
	void refusesIncoherentClaims() {
		HarnessPackageTagAt sameTagElsewhere = new HarnessPackageTagAt(new HarnessPackageTag("v0.2.0"),
				new HarnessCommitSha("d".repeat(40)));
		assertThatThrownBy(() -> new RolloutClaims(CALL, PUSHER, TOKEN, REPO, COMMIT, List.of(TAG_020, sameTagElsewhere),
				PENDING, ISSUED, EXPIRES)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new RolloutClaims(CALL, PUSHER, TOKEN, REPO, COMMIT, List.of(), PENDING, ISSUED, ISSUED))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("claims the tags a request names exactly, in any order, and no others")
	void claimsTags() {
		assertThat(claims().claimsTags(List.of(TAG_020, TAG_015))).isTrue();
		assertThat(claims().claimsTags(List.of(TAG_015, TAG_020))).isTrue();
		assertThat(claims().claimsTags(List.of(TAG_020))).isFalse();
		assertThat(claims().claimsTags(List.of(TAG_020, TAG_015, TAG_015))).isFalse();
		assertThat(claims().claimsTags(List.of())).isFalse();
	}

	@Test
	@DisplayName("decoding is strict: any line out of place, missing, repeated, unknown or extra is refused")
	void decodeIsStrict() {
		for (String broken : List.of(
				CANONICAL.replace("b6p-package-rollout-claims/1", "b6p-package-rollout-claims/2"),
				CANONICAL.substring(0, CANONICAL.length() - 1),
				CANONICAL + "extra=1\n",
				CANONICAL + "\n",
				CANONICAL.replace("pending=push-7f3a9c\n", ""),
				CANONICAL.replace("repo=b6p-audit-api-v2\n", "repo=b6p-audit-api-v2\nrepo=b6p-audit-api-v2\n"),
				// Tags out of order, and a tag twice.
				CANONICAL.replace("tag=v0.1.5 bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb\ntag=v0.2.0 cccccccccccccccccccccccccccccccccccccccc",
						"tag=v0.2.0 cccccccccccccccccccccccccccccccccccccccc\ntag=v0.1.5 bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"),
				CANONICAL.replace("tag=v0.1.5 bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
						"tag=v0.2.0 cccccccccccccccccccccccccccccccccccccccc"),
				// Values their types refuse.
				CANONICAL.replace("pusher=222222:-4242", "pusher=222222:4242"),
				CANONICAL.replace("pusher=222222:-4242", "pusher=222222:-04242"),
				CANONICAL.replace("repo=b6p-audit-api-v2", "repo=B6P-Audit"),
				CANONICAL.replace("commit=cccc", "commit=CCCC"),
				CANONICAL.replace("pending=push-7f3a9c", "pending=push 7f3a9c"),
				CANONICAL.replace("issued=1796925600", "issued=+1796925600"),
				CANONICAL.replace("expires=1796926200", "expires=1796925600"),
				CANONICAL.replace("token=ab", "token=AB"),
				CANONICAL.replace("tag=v0.1.5 bbbb", "tag=v0.1.5  bbbb"),
				// The call: an unknown operation, a tenant call without its tenant, sets out of order or twice, a
				// package call with a tenant, a tenant that is not one.
				CANONICAL.replace("operation=apply", "operation=promote"),
				CANONICAL.replace("tenant=U9000000000001\n", ""),
				CANONICAL.replace("set=main\nset=staging = second", "set=staging = second\nset=main"),
				CANONICAL.replace("set=staging = second", "set=main"),
				CANONICAL.replace("operation=apply", "operation=check"),
				CANONICAL.replace("tenant=U9000000000001", "tenant=u9000000000001"),
				CANONICAL.replace("operation=apply\ntenant=U9000000000001\n", "tenant=U9000000000001\noperation=apply\n"),
				// Windows line ends.
				CANONICAL.replace("\n", "\r\n"))) {
			assertThatThrownBy(() -> RolloutClaims.decode(broken.getBytes(StandardCharsets.UTF_8)))
					.as(broken).isInstanceOf(IllegalArgumentException.class);
		}
		assertThatThrownBy(() -> RolloutClaims.decode(new byte[RolloutClaims.MAX_ENCODED_BYTES + 1]))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("toString names the push but never the token hash")
	void toStringRedactsTheToken() {
		assertThat(claims().toString()).contains("b6p-audit-api-v2", "push-7f3a9c", "222222:-4242")
				.doesNotContain("abab");
		assertThat(TOKEN.toString()).doesNotContain("abab");
	}

	@Test
	@DisplayName("a package call carries only its operation; a tenant call with no sets signs \"every set\"")
	void callLines() {
		String check = new String(RolloutFixtures.claims(new OfPackage(PackageOperation.CHECK)).encode(),
				StandardCharsets.UTF_8);
		assertThat(check).startsWith("b6p-package-rollout-claims/1\noperation=check\npusher=").doesNotContain("tenant=",
				"set=");
		RolloutClaims everySet = RolloutFixtures.claims(new InTenant(TenantOperation.TEST, TENANT, List.of()));
		assertThat(new String(everySet.encode(), StandardCharsets.UTF_8))
				.startsWith("b6p-package-rollout-claims/1\noperation=test\ntenant=U9000000000001\npusher=");
		assertThat(RolloutClaims.decode(everySet.encode())).isEqualTo(everySet);
		RolloutClaims consumers = RolloutFixtures.claims(new OfPackage(PackageOperation.CONSUMERS));
		assertThat(RolloutClaims.decode(consumers.encode())).isEqualTo(consumers);
	}

	@Test
	@DisplayName("a tenant call covers exactly its operation, its tenant and its sets: no other tenant, no apply for a "
			+ "test, no widening or narrowing of the sets")
	void covers() {
		InTenant apply = (InTenant) CALL;
		assertThat(apply.covers(TenantOperation.APPLY, TENANT, List.of(SET_MAIN, SET_STAGING))).isTrue();
		assertThat(apply.covers(TenantOperation.APPLY, TENANT, List.of(SET_STAGING, SET_MAIN))).isTrue();
		// Another tenant.
		assertThat(apply.covers(TenantOperation.APPLY, new RolloutTenant("U9000000000002"),
				List.of(SET_MAIN, SET_STAGING))).isFalse();
		// The other operation, both ways.
		assertThat(apply.covers(TenantOperation.TEST, TENANT, List.of(SET_MAIN, SET_STAGING))).isFalse();
		InTenant test = new InTenant(TenantOperation.TEST, TENANT, List.of(SET_MAIN));
		assertThat(test.covers(TenantOperation.APPLY, TENANT, List.of(SET_MAIN))).isFalse();
		// Widened to every set (empty), widened by one, narrowed, repeated.
		assertThat(apply.covers(TenantOperation.APPLY, TENANT, List.of())).isFalse();
		assertThat(apply.covers(TenantOperation.APPLY, TENANT,
				List.of(SET_MAIN, SET_STAGING, new HarnessSetName("third")))).isFalse();
		assertThat(apply.covers(TenantOperation.APPLY, TENANT, List.of(SET_MAIN))).isFalse();
		assertThat(apply.covers(TenantOperation.APPLY, TENANT, List.of(SET_MAIN, SET_STAGING, SET_MAIN))).isFalse();
		// "Every set" signed covers only "every set".
		InTenant everySet = new InTenant(TenantOperation.APPLY, TENANT, List.of());
		assertThat(everySet.covers(TenantOperation.APPLY, TENANT, List.of())).isTrue();
		assertThat(everySet.covers(TenantOperation.APPLY, TENANT, List.of(SET_MAIN))).isFalse();
		assertThatThrownBy(() -> new InTenant(TenantOperation.APPLY, TENANT, List.of(SET_MAIN, SET_MAIN)))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
