package dev.bluestep.rollout;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Signing and verifying the rollout's claims (R-106): HMAC-SHA-256 over the claims' canonical encoding, carried in one
 * header, {@value #HEADER}.
 *
 * <p><b>The header</b> is {@code v1.<payload>.<mac>}: the claims' canonical bytes ({@link RolloutClaims#encode}) in
 * unpadded base64url, and the HMAC-SHA-256, under the signing key, of the ASCII text {@code v1.<payload>}, also unpadded
 * base64url. The version prefix is inside what is signed, so a later format cannot be confused with this one.</p>
 *
 * <p><b>Verification</b> ({@link #verify}), in this order, each failure a {@link Refused} that names its reason:
 * a header is present ({@code SIGNATURE_MISSING}); a key is held ({@code SIGNING_UNCONFIGURED}); the header has the
 * shape and its MAC matches under some held key, compared in constant time ({@code SIGNATURE_INVALID}); only then are
 * the signed bytes decoded, strictly ({@code SIGNATURE_INVALID}); the claims were not issued later than now plus the
 * skew and do not live longer than the policy's lifetime ({@code SIGNATURE_INVALID}); and they have not expired, less
 * the skew ({@code SIGNATURE_EXPIRED}).</p>
 *
 * <p>Stateless and thread-safe. Nothing here logs; a refusal's message never carries the header, a key or a hash.</p>
 */
public final class RolloutSignatures {

	/** The header the signed claims ride in, on every call to the package-rollout surface. */
	public static final String HEADER = "B6P-Package-Rollout-Signature";

	/** The only format: its prefix, signed with the payload. */
	public static final String VERSION = "v1";

	/** The longest header read: the longest encoding, base64url, plus the MAC and the dots. */
	public static final int MAX_HEADER_CHARS = 4 * (RolloutClaims.MAX_ENCODED_BYTES / 3 + 1) + 64;

	private static final String HMAC = "HmacSHA256";
	private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
	private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

	private RolloutSignatures() {
	}

	/**
	 * How long verified claims may live, and how far apart the two sides' clocks may be.
	 *
	 * @param clockSkew   how far the gateway's clock may be from web-global's, either way
	 * @param maxLifetime the longest span from issue to expiry web-global accepts
	 */
	public record Policy(Duration clockSkew, Duration maxLifetime) {

		/** Sixty seconds of skew; fifteen minutes of life, which one call (a tenant's apply) never outlasts. */
		public static final Policy STANDARD = new Policy(Duration.ofSeconds(60), Duration.ofMinutes(15));

		/** Requires a non-negative skew and a positive lifetime. */
		public Policy {
			Objects.requireNonNull(clockSkew, "clockSkew");
			Objects.requireNonNull(maxLifetime, "maxLifetime");
			if (clockSkew.isNegative()) {
				throw new IllegalArgumentException("the clock skew is negative");
			}
			if (maxLifetime.isNegative() || maxLifetime.isZero()) {
				throw new IllegalArgumentException("the lifetime is not positive");
			}
		}
	}

	/** What verifying one header came to. */
	public sealed interface Verification {
	}

	/**
	 * The header verified: these are the claims the gateway signed, live now.
	 *
	 * @param claims the claims
	 */
	public record Verified(RolloutClaims claims) implements Verification {

		/** Requires the claims. */
		public Verified {
			Objects.requireNonNull(claims, "claims");
		}
	}

	/**
	 * The header did not verify.
	 *
	 * @param reason why, as the surface answers it
	 * @param why    why, in words, for a log line; never the header, a key or a hash
	 */
	public record Refused(PackageRolloutRefusalReason reason, String why) implements Verification {

		/** Requires both. */
		public Refused {
			Objects.requireNonNull(reason, "reason");
			Objects.requireNonNull(why, "why");
		}
	}

	/**
	 * Signs {@code claims} with the signing key (the first {@code keys} holds).
	 *
	 * @param claims the claims
	 * @param keys   the keys
	 * @return the header's value
	 */
	public static String sign(RolloutClaims claims, RolloutSigningKeys keys) {
		String signed = VERSION + "." + ENCODER.encodeToString(claims.encode());
		return signed + "." + ENCODER.encodeToString(mac(keys.signing(), signed));
	}

	/**
	 * Verifies one header (see the type's description for the order of the checks).
	 *
	 * @param header the header's value, or empty when absent
	 * @param keys   the keys web-global holds, or empty when it holds none that parse
	 * @param now    the time to judge the expiry by
	 * @param policy the skew and the longest lifetime
	 * @return the claims, or why not
	 */
	public static Verification verify(Optional<String> header, Optional<RolloutSigningKeys> keys, Instant now,
			Policy policy) {
		if (header.isEmpty() || header.get().isBlank()) {
			return new Refused(PackageRolloutRefusalReason.SIGNATURE_MISSING, "no signature");
		}
		if (keys.isEmpty()) {
			return new Refused(PackageRolloutRefusalReason.SIGNING_UNCONFIGURED, "no signing key is configured");
		}
		String value = header.get();
		if (value.length() > MAX_HEADER_CHARS) {
			return new Refused(PackageRolloutRefusalReason.SIGNATURE_INVALID, "the signature is too long");
		}
		int last = value.lastIndexOf('.');
		int first = value.indexOf('.');
		if (first < 0 || first == last || !VERSION.equals(value.substring(0, first))) {
			return new Refused(PackageRolloutRefusalReason.SIGNATURE_INVALID, "not a v1 signature");
		}
		String signed = value.substring(0, last);
		byte[] presented;
		byte[] payload;
		try {
			presented = DECODER.decode(value.substring(last + 1));
			payload = DECODER.decode(value.substring(first + 1, last));
		}
		catch (IllegalArgumentException _) {
			return new Refused(PackageRolloutRefusalReason.SIGNATURE_INVALID, "the signature is not base64url");
		}
		boolean matched = false;
		for (byte[] key : keys.get().verifying()) {
			// Every key is tried, whichever matches, so the time taken does not say which one did.
			matched |= MessageDigest.isEqual(mac(key, signed), presented);
		}
		if (!matched) {
			return new Refused(PackageRolloutRefusalReason.SIGNATURE_INVALID, "the signature does not verify");
		}
		RolloutClaims claims;
		try {
			claims = RolloutClaims.decode(payload);
		}
		catch (IllegalArgumentException e) {
			return new Refused(PackageRolloutRefusalReason.SIGNATURE_INVALID, "the signed claims are malformed: "
					+ e.getMessage());
		}
		if (claims.issuedAt().isAfter(now.plus(policy.clockSkew()))) {
			return new Refused(PackageRolloutRefusalReason.SIGNATURE_INVALID, "the claims are issued in the future");
		}
		if (Duration.between(claims.issuedAt(), claims.expiresAt()).compareTo(policy.maxLifetime()) > 0) {
			return new Refused(PackageRolloutRefusalReason.SIGNATURE_INVALID, "the claims live longer than "
					+ policy.maxLifetime());
		}
		if (!claims.expiresAt().plus(policy.clockSkew()).isAfter(now)) {
			return new Refused(PackageRolloutRefusalReason.SIGNATURE_EXPIRED, "the claims expired at "
					+ claims.expiresAt());
		}
		return new Verified(claims);
	}

	private static byte[] mac(byte[] key, String signed) {
		try {
			Mac mac = Mac.getInstance(HMAC);
			mac.init(new SecretKeySpec(key, HMAC));
			return mac.doFinal(signed.getBytes(StandardCharsets.US_ASCII));
		}
		catch (GeneralSecurityException e) {
			throw new IllegalStateException("HmacSHA256 is unavailable", e);
		}
	}
}
