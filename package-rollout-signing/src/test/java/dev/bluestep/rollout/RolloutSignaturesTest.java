package dev.bluestep.rollout;

import static dev.bluestep.rollout.RolloutFixtures.EXPIRES;
import static dev.bluestep.rollout.RolloutFixtures.ISSUED;
import static dev.bluestep.rollout.RolloutFixtures.KEY_A;
import static dev.bluestep.rollout.RolloutFixtures.KEY_B;
import static dev.bluestep.rollout.RolloutFixtures.NONCE;
import static dev.bluestep.rollout.RolloutFixtures.REPO;
import static dev.bluestep.rollout.RolloutFixtures.claims;
import static dev.bluestep.rollout.RolloutFixtures.keys;
import static dev.bluestep.rollout.RolloutFixtures.systemRead;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.rollout.RolloutSignatures.ConsumerReadVerification;
import dev.bluestep.rollout.RolloutSignatures.Policy;
import dev.bluestep.rollout.RolloutSignatures.Refused;
import dev.bluestep.rollout.RolloutSignatures.Verification;
import dev.bluestep.rollout.RolloutSignatures.Verified;
import dev.bluestep.rollout.RolloutSignatures.VerifiedSystemRead;

@DisplayName("signing and verifying the rollout's claims")
class RolloutSignaturesTest {

	private static final Instant NOW = ISSUED.plusSeconds(30);

	private static Verification verify(String header, String secret, Instant now) {
		return RolloutSignatures.verify(Optional.of(header), Optional.of(keys(secret)), now, Policy.STANDARD);
	}

	private static PackageRolloutRefusalReason refusal(Verification verification) {
		assertThat(verification).isInstanceOf(Refused.class);
		return ((Refused) verification).reason();
	}

	@Test
	@DisplayName("a signature made with the key verifies to the very claims signed")
	void validSignatureVerifies() {
		String header = RolloutSignatures.sign(claims(), keys(KEY_A));
		assertThat(header).startsWith("v1.").doesNotContain("=").matches("^v1\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$");
		assertThat(verify(header, KEY_A, NOW)).isEqualTo(new Verified(claims()));
	}

	@Test
	@DisplayName("tampered claims, a tampered MAC, another version or shape do not verify")
	void tamperedSignatureIsRefused() {
		String header = RolloutSignatures.sign(claims(), keys(KEY_A));
		String[] parts = header.split("\\.");
		String otherCommit = new String(claims().encode(), StandardCharsets.UTF_8).replace("commit=cccc", "commit=dddd");
		String tamperedPayload = "v1." + Base64.getUrlEncoder().withoutPadding()
				.encodeToString(otherCommit.getBytes(StandardCharsets.UTF_8)) + "." + parts[2];
		assertThat(refusal(verify(tamperedPayload, KEY_A, NOW))).isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);

		char last = parts[2].charAt(parts[2].length() - 2);
		String tamperedMac = parts[0] + "." + parts[1] + "." + parts[2].substring(0, parts[2].length() - 2)
				+ (last == 'A' ? 'B' : 'A') + parts[2].charAt(parts[2].length() - 1);
		assertThat(refusal(verify(tamperedMac, KEY_A, NOW))).isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);

		for (String malformed : List.of("v2." + parts[1] + "." + parts[2], parts[1] + "." + parts[2], "v1." + parts[1],
				"v1.." + parts[2], header + ".", "v1." + parts[1] + "." + parts[2] + "==", "v1.@@@." + parts[2],
				"v1." + "A".repeat(RolloutSignatures.MAX_HEADER_CHARS) + "." + parts[2])) {
			assertThat(refusal(verify(malformed, KEY_A, NOW))).as(malformed)
					.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);
		}
	}

	@Test
	@DisplayName("a signature made with another key does not verify")
	void wrongKeyIsRefused() {
		String header = RolloutSignatures.sign(claims(), keys(KEY_B));
		assertThat(refusal(verify(header, KEY_A, NOW))).isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);
	}

	@Test
	@DisplayName("claims past their expiry are refused as expired; within the clock skew they still verify")
	void expiredIsRefused() {
		String header = RolloutSignatures.sign(claims(), keys(KEY_A));
		assertThat(verify(header, KEY_A, EXPIRES.plusSeconds(59))).isInstanceOf(Verified.class);
		assertThat(refusal(verify(header, KEY_A, EXPIRES.plusSeconds(60))))
				.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_EXPIRED);
		assertThat(refusal(verify(header, KEY_A, EXPIRES.plus(Duration.ofDays(1)))))
				.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_EXPIRED);
	}

	@Test
	@DisplayName("claims issued in the future beyond the skew, or living longer than the policy allows, are refused")
	void futureOrLongLivedIsRefused() {
		String header = RolloutSignatures.sign(claims(), keys(KEY_A));
		assertThat(verify(header, KEY_A, ISSUED.minusSeconds(60))).isInstanceOf(Verified.class);
		assertThat(refusal(verify(header, KEY_A, ISSUED.minusSeconds(61))))
				.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);

		RolloutClaims longLived = new RolloutClaims(claims().call(), claims().pusher(), claims().token(), claims().repo(),
				claims().commit(), claims().tags(), claims().pendingId(), ISSUED, ISSUED.plus(Duration.ofMinutes(16)));
		assertThat(refusal(verify(RolloutSignatures.sign(longLived, keys(KEY_A)), KEY_A, NOW)))
				.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);
	}

	@Test
	@DisplayName("no header is SIGNATURE_MISSING; no key held is SIGNING_UNCONFIGURED")
	void missingAndUnconfigured() {
		String header = RolloutSignatures.sign(claims(), keys(KEY_A));
		assertThat(refusal(RolloutSignatures.verify(Optional.empty(), Optional.of(keys(KEY_A)), NOW, Policy.STANDARD)))
				.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_MISSING);
		assertThat(refusal(RolloutSignatures.verify(Optional.of(" "), Optional.of(keys(KEY_A)), NOW, Policy.STANDARD)))
				.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_MISSING);
		assertThat(refusal(RolloutSignatures.verify(Optional.of(header), Optional.empty(), NOW, Policy.STANDARD)))
				.isEqualTo(PackageRolloutRefusalReason.SIGNING_UNCONFIGURED);
	}

	@Test
	@DisplayName("a rotation: the first key signs, every key verifies")
	void rotation() {
		RolloutSigningKeys rotating = keys(KEY_B + "," + KEY_A);
		assertThat(rotating.count()).isEqualTo(2);
		String signedWithNew = RolloutSignatures.sign(claims(), rotating);
		assertThat(verify(signedWithNew, KEY_B, NOW)).isInstanceOf(Verified.class);
		assertThat(refusal(verify(signedWithNew, KEY_A, NOW))).isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);
		String signedWithOld = RolloutSignatures.sign(claims(), keys(KEY_A));
		assertThat(RolloutSignatures.verify(Optional.of(signedWithOld), Optional.of(rotating), NOW, Policy.STANDARD))
				.isInstanceOf(Verified.class);
	}

	@Test
	@DisplayName("a refusal's message never carries the header")
	void refusalNamesNoSecret() {
		String header = RolloutSignatures.sign(claims(), keys(KEY_B));
		Verification refused = verify(header, KEY_A, NOW);
		assertThat(((Refused) refused).why()).doesNotContain(header.split("\\.")[1]).doesNotContain(header.split("\\.")[2]);
	}

	private static ConsumerReadVerification verifyRead(String header, String secret, Instant now) {
		return RolloutSignatures.verifyConsumerRead(Optional.of(header), Optional.of(keys(secret)), now, Policy.STANDARD);
	}

	private static PackageRolloutRefusalReason readRefusal(ConsumerReadVerification verification) {
		assertThat(verification).isInstanceOf(Refused.class);
		return ((Refused) verification).reason();
	}

	@Test
	@DisplayName("the system read claim verifies for the consumer read, to the very claim signed")
	void systemReadVerifiesForTheConsumerRead() {
		String header = RolloutSignatures.sign(systemRead(), keys(KEY_A));
		assertThat(header).startsWith("v1.").matches("^v1\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$");
		assertThat(verifyRead(header, KEY_A, NOW)).isEqualTo(new VerifiedSystemRead(systemRead()));
	}

	@Test
	@DisplayName("the system read claim is refused CLAIMS_MISMATCH by every other call's verification")
	void systemReadIsRefusedForAnyOtherCall() {
		String header = RolloutSignatures.sign(systemRead(), keys(KEY_A));
		assertThat(refusal(verify(header, KEY_A, NOW))).isEqualTo(PackageRolloutRefusalReason.CLAIMS_MISMATCH);
	}

	@Test
	@DisplayName("a pusher's claims verify unchanged for the consumer read, as for every other call")
	void pushersClaimsVerifyForTheConsumerRead() {
		String header = RolloutSignatures.sign(claims(), keys(KEY_A));
		assertThat(verifyRead(header, KEY_A, NOW)).isEqualTo(new Verified(claims()));
		assertThat(verify(header, KEY_A, NOW)).isEqualTo(new Verified(claims()));
	}

	@Test
	@DisplayName("the system read claim keeps every rule of the pusher's: key, MAC, skew, lifetime and expiry")
	void systemReadKeepsEveryRule() {
		String header = RolloutSignatures.sign(systemRead(), keys(KEY_A));
		assertThat(readRefusal(verifyRead(header, KEY_B, NOW))).isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);

		String[] parts = header.split("\\.");
		String otherRepo = new String(systemRead().encode(), StandardCharsets.UTF_8).replace("repo=b6p-audit-api-v2",
				"repo=b6p-other-package");
		String tampered = "v1." + Base64.getUrlEncoder().withoutPadding()
				.encodeToString(otherRepo.getBytes(StandardCharsets.UTF_8)) + "." + parts[2];
		assertThat(readRefusal(verifyRead(tampered, KEY_A, NOW))).isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);

		assertThat(verifyRead(header, KEY_A, EXPIRES.plusSeconds(59))).isInstanceOf(VerifiedSystemRead.class);
		assertThat(readRefusal(verifyRead(header, KEY_A, EXPIRES.plusSeconds(60))))
				.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_EXPIRED);
		assertThat(verifyRead(header, KEY_A, ISSUED.minusSeconds(60))).isInstanceOf(VerifiedSystemRead.class);
		assertThat(readRefusal(verifyRead(header, KEY_A, ISSUED.minusSeconds(61))))
				.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);

		SystemReadClaims longLived = new SystemReadClaims(systemRead().repo(), NONCE, ISSUED,
				ISSUED.plus(Duration.ofMinutes(16)));
		assertThat(readRefusal(verifyRead(RolloutSignatures.sign(longLived, keys(KEY_A)), KEY_A, NOW)))
				.isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);

		assertThat(readRefusal(RolloutSignatures.verifyConsumerRead(Optional.empty(), Optional.of(keys(KEY_A)), NOW,
				Policy.STANDARD))).isEqualTo(PackageRolloutRefusalReason.SIGNATURE_MISSING);
		assertThat(readRefusal(RolloutSignatures.verifyConsumerRead(Optional.of(header), Optional.empty(), NOW,
				Policy.STANDARD))).isEqualTo(PackageRolloutRefusalReason.SIGNING_UNCONFIGURED);
	}

	@Test
	@DisplayName("two system reads of one package in the same second are two signatures, and each verifies")
	void twoSystemReadsInOneSecondAreTwoSignatures() {
		SystemReadClaims first = SystemReadClaims.issue(REPO, ISSUED, EXPIRES);
		SystemReadClaims second = SystemReadClaims.issue(REPO, ISSUED, EXPIRES);
		String firstHeader = RolloutSignatures.sign(first, keys(KEY_A));
		String secondHeader = RolloutSignatures.sign(second, keys(KEY_A));
		assertThat(firstHeader).isNotEqualTo(secondHeader);
		assertThat(firstHeader.substring(firstHeader.lastIndexOf('.')))
				.isNotEqualTo(secondHeader.substring(secondHeader.lastIndexOf('.')));
		assertThat(verifyRead(firstHeader, KEY_A, NOW)).isEqualTo(new VerifiedSystemRead(first));
		assertThat(verifyRead(secondHeader, KEY_A, NOW)).isEqualTo(new VerifiedSystemRead(second));
	}

	@Test
	@DisplayName("1.1.0's system read claim, with no nonce, is refused SIGNATURE_INVALID though its MAC is good")
	void theOlderSystemReadFormatIsRefused() {
		String older = """
				b6p-package-rollout-system-read/1
				operation=consumers
				repo=b6p-audit-api-v2
				issued=1796925600
				expires=1796926200
				""";
		assertThat(signedUnderKeyA(new String(systemRead().encode(), StandardCharsets.UTF_8)))
				.isEqualTo(RolloutSignatures.sign(systemRead(), keys(KEY_A)));
		String header = signedUnderKeyA(older);
		assertThat(readRefusal(verifyRead(header, KEY_A, NOW))).isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);
		assertThat(refusal(verify(header, KEY_A, NOW))).isEqualTo(PackageRolloutRefusalReason.SIGNATURE_INVALID);
	}

	/** A good v1 signature over any payload: what a signer that encoded it so would send. */
	private static String signedUnderKeyA(String payload) {
		String signed = "v1." + Base64.getUrlEncoder().withoutPadding()
				.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(keys(KEY_A).signing(), "HmacSHA256"));
			return signed + "." + Base64.getUrlEncoder().withoutPadding()
					.encodeToString(mac.doFinal(signed.getBytes(StandardCharsets.US_ASCII)));
		}
		catch (GeneralSecurityException e) {
			throw new IllegalStateException(e);
		}
	}
}
