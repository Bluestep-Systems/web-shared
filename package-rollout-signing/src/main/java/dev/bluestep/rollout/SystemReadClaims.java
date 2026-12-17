package dev.bluestep.rollout;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import dev.bluestep.harness.dto.packagerollout.HarnessPackageName;

/**
 * The gateway's system read claim (1.1.0, CU-1k5g91bvxr0, rulings R-164 and R-166; its nonce 1.1.1, R-179): what it
 * vouches for when it reads who runs a package with no person behind the call, as its crash-recovery reconciler does
 * after a restart, when it holds no true-super's push token to sign as. It authorizes the consumer read of one package
 * ({@code GET consumers}) and nothing else: no tree check, no tenant's test or apply, no other package. It names no
 * pusher and no token, so nothing about a person can be read from it or re-checked for it.
 *
 * <p><b>Canonical encoding</b> ({@link #encode()}): UTF-8 lines, each ending {@code \n}, in this fixed order:</p>
 * <pre>
 * b6p-package-rollout-system-read/2
 * operation=consumers
 * repo=&lt;package name&gt;
 * nonce=&lt;22 base64url characters&gt;
 * issued=&lt;epoch seconds&gt;
 * expires=&lt;epoch seconds&gt;
 * </pre>
 * <p>The first line is not {@link RolloutClaims#FORMAT}, so a verifier from before 1.1.0, which decodes every verified
 * payload as {@link RolloutClaims}, refuses this one as malformed ({@code SIGNATURE_INVALID}) rather than reading it as
 * a pusher's claims. The {@code operation=} line can only say {@code consumers}: the claim names the one call it
 * authorizes, so a later kind of system read would be a new format, never a wider reading of this one. {@link #decode}
 * is strict, as {@link RolloutClaims#decode} is.</p>
 *
 * <p><b>The nonce</b> ({@link SystemReadNonce}, 128 random bits): the claim names no person and no pod, so two claims
 * for one package issued in the same second, by two gateway pods, would otherwise be the same bytes and the same
 * signature, and web-global, which takes each signature once, would refuse the second as already used. The nonce is
 * required and held to one spelling. Format {@code /1} (1.1.0's, the same lines without it) is no longer read: its first
 * line is neither format, so a 1.1.1 verifier refuses it as malformed ({@code SIGNATURE_INVALID}). Nothing signed
 * {@code /1} in production: 1.1.0 had no deployed consumer.</p>
 *
 * <p>It is signed and verified as the pusher's claims are ({@link RolloutSignatures#sign(SystemReadClaims,
 * RolloutSigningKeys)}, {@link RolloutSignatures#verifyConsumerRead}): the same header, key, clock skew and longest
 * lifetime; and web-global takes each signature once, as it does theirs.</p>
 *
 * @param repo      the marketplace package whose consumers may be read
 * @param nonce     what makes this claim unlike any other, {@link SystemReadNonce#random()} for a new one
 * @param issuedAt  when the gateway signed, whole seconds
 * @param expiresAt after which web-global refuses the claim, whole seconds, after {@code issuedAt}
 */
public record SystemReadClaims(HarnessPackageName repo, SystemReadNonce nonce, Instant issuedAt, Instant expiresAt) {

	/** The first line: this kind of claim and its version. */
	public static final String FORMAT = "b6p-package-rollout-system-read/2";

	/** The one call it authorizes, on its {@code operation=} line. */
	public static final RolloutCall.PackageOperation OPERATION = RolloutCall.PackageOperation.CONSUMERS;

	/** The longest encoding {@link #decode} reads, in bytes: a package name, a nonce and two times are far less. */
	public static final int MAX_ENCODED_BYTES = 1024;

	private static final String OPERATION_KEY = "operation=";
	private static final String REPO_KEY = "repo=";
	private static final String NONCE_KEY = "nonce=";
	private static final String ISSUED_KEY = "issued=";
	private static final String EXPIRES_KEY = "expires=";

	/**
	 * Requires every component and an expiry after the issue; truncates both instants to whole seconds, so the claim and
	 * its encoding are one-to-one.
	 */
	public SystemReadClaims {
		Objects.requireNonNull(repo, "repo");
		Objects.requireNonNull(nonce, "nonce");
		Objects.requireNonNull(issuedAt, "issuedAt");
		Objects.requireNonNull(expiresAt, "expiresAt");
		issuedAt = issuedAt.truncatedTo(ChronoUnit.SECONDS);
		expiresAt = expiresAt.truncatedTo(ChronoUnit.SECONDS);
		if (!expiresAt.isAfter(issuedAt)) {
			throw new IllegalArgumentException("the claim expires before it is issued");
		}
	}

	/**
	 * A new claim for the consumer read of {@code repo}, with a fresh nonce: what the gateway signs.
	 *
	 * @param repo      the package whose consumers it reads
	 * @param issuedAt  when it signs
	 * @param expiresAt when the claim expires, after {@code issuedAt}
	 * @return the claim, unlike every other
	 */
	public static SystemReadClaims issue(HarnessPackageName repo, Instant issuedAt, Instant expiresAt) {
		return new SystemReadClaims(repo, SystemReadNonce.random(), issuedAt, expiresAt);
	}

	/**
	 * Whether {@code bytes} begin as this kind of claim: its format line, whatever follows. Says which decoder a verified
	 * payload is for; decoding is still strict.
	 *
	 * @param bytes a verified payload
	 * @return whether its first line is {@link #FORMAT}
	 */
	static boolean isOfThisKind(byte[] bytes) {
		byte[] prefix = (FORMAT + "\n").getBytes(StandardCharsets.UTF_8);
		if (bytes.length < prefix.length) {
			return false;
		}
		for (int i = 0; i < prefix.length; i++) {
			if (bytes[i] != prefix[i]) {
				return false;
			}
		}
		return true;
	}

	/**
	 * The canonical encoding (see the type's description).
	 *
	 * @return the UTF-8 bytes the gateway signs
	 */
	public byte[] encode() {
		return (FORMAT + "\n" + OPERATION_KEY + OPERATION.wireName() + "\n" + REPO_KEY + repo.value() + "\n" + NONCE_KEY
				+ nonce.value() + "\n" + ISSUED_KEY + issuedAt.getEpochSecond() + "\n" + EXPIRES_KEY
				+ expiresAt.getEpochSecond() + "\n").getBytes(StandardCharsets.UTF_8);
	}

	/**
	 * Reads the canonical encoding back, strictly.
	 *
	 * @param encoded the bytes, as signed
	 * @return the claim
	 * @throws IllegalArgumentException when the bytes are not exactly one canonical encoding: too long, another format,
	 *                                  another operation, a line out of place, missing or extra (the nonce's
	 *                                  included), a value its type refuses, or anything after the last line
	 */
	public static SystemReadClaims decode(byte[] encoded) {
		if (encoded.length > MAX_ENCODED_BYTES) {
			throw new IllegalArgumentException("the claim is too long");
		}
		String text = new String(encoded, StandardCharsets.UTF_8);
		if (!text.endsWith("\n")) {
			throw new IllegalArgumentException("the claim does not end with a line break");
		}
		String[] lines = text.substring(0, text.length() - 1).split("\n", -1);
		if (lines.length != 6) {
			throw new IllegalArgumentException("the claim does not have exactly its six lines");
		}
		if (!FORMAT.equals(lines[0])) {
			throw new IllegalArgumentException("not a system read claim");
		}
		if (!(OPERATION_KEY + OPERATION.wireName()).equals(lines[1])) {
			throw new IllegalArgumentException("a system read claim authorizes the consumer read alone");
		}
		HarnessPackageName repo = new HarnessPackageName(value(lines[2], REPO_KEY));
		SystemReadNonce nonce = new SystemReadNonce(value(lines[3], NONCE_KEY));
		Instant issuedAt = Instant.ofEpochSecond(RolloutClaims.secondsOf(value(lines[4], ISSUED_KEY)));
		Instant expiresAt = Instant.ofEpochSecond(RolloutClaims.secondsOf(value(lines[5], EXPIRES_KEY)));
		return new SystemReadClaims(repo, nonce, issuedAt, expiresAt);
	}

	private static String value(String line, String key) {
		if (!line.startsWith(key)) {
			throw new IllegalArgumentException("expected the " + key.substring(0, key.length() - 1) + " line");
		}
		return line.substring(key.length());
	}
}
