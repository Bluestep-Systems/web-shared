package dev.bluestep.rollout;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The HMAC keys the rollout's claims are signed and verified with, as one secret holds them (R-106).
 *
 * <p><b>Where the key lives.</b> One Bitwarden secret, {@code WEB_GLOBAL_PACKAGE_ROLLOUT_SIGNING_KEY}, mounted into both
 * the gateway and web-global by their charts (as the gateway's registry key is web-global's
 * {@code WEB_GLOBAL_REGISTRY_KEY}), and followed live by each side's rotating-secret registry. It is not the registry
 * key: a leaked gateway key alone then cannot ask web-global to act as a fleet super.</p>
 *
 * <p><b>Format and rotation.</b> The secret is one key, or several separated by commas: the FIRST signs, and every key
 * verifies. A rotation is three edits of the one secret, each left to reach every pod (ESO's refresh plus the kubelet's
 * sync) before the next: {@code old,new} (verifiers learn the new key), then {@code new,old} (signers switch), then
 * {@code new}. No call is refused at any step.</p>
 *
 * <p><b>Fail closed.</b> Each key is at least {@value #MIN_KEY_BYTES} bytes of UTF-8 (e.g. {@code openssl rand -base64
 * 48}). A blank secret, an empty entry or a short key reads as no keys at all ({@link #parse} answers empty), so a
 * half-edited secret refuses every call rather than verifying with whatever part of it parsed.</p>
 *
 * <p>Never rendered: {@link #toString()} names only how many keys are held.</p>
 */
public final class RolloutSigningKeys {

	/** The shortest key, in bytes: HMAC-SHA-256's own block of security. */
	public static final int MIN_KEY_BYTES = 32;

	/** The most keys one secret holds: the one signing, and the one a rotation is leaving. */
	public static final int MAX_KEYS = 2;

	private final List<byte[]> keys;

	private RolloutSigningKeys(List<byte[]> keys) {
		this.keys = keys;
	}

	/**
	 * The keys a secret's value holds.
	 *
	 * @param secret the value as mounted, or empty when the secret is absent or withdrawn
	 * @return the keys, the signing one first; empty when the value is absent, blank, holds an empty or short entry, or
	 *         more than {@value #MAX_KEYS} keys
	 */
	public static Optional<RolloutSigningKeys> parse(Optional<String> secret) {
		if (secret.isEmpty() || secret.get().isBlank()) {
			return Optional.empty();
		}
		String[] entries = secret.get().split(",", -1);
		if (entries.length > MAX_KEYS) {
			return Optional.empty();
		}
		List<byte[]> keys = new ArrayList<>(entries.length);
		for (String entry : entries) {
			byte[] key = entry.strip().getBytes(StandardCharsets.UTF_8);
			if (key.length < MIN_KEY_BYTES) {
				return Optional.empty();
			}
			keys.add(key);
		}
		return Optional.of(new RolloutSigningKeys(List.copyOf(keys)));
	}

	/** The key that signs: the first. A copy. */
	byte[] signing() {
		return keys.getFirst().clone();
	}

	/** Every key that verifies, the signing one first. Copies. */
	List<byte[]> verifying() {
		return keys.stream().map(byte[]::clone).toList();
	}

	/** How many keys are held: 1, or 2 during a rotation. */
	public int count() {
		return keys.size();
	}

	/** Redacted: names only how many keys are held. */
	@Override
	public String toString() {
		return "RolloutSigningKeys[" + keys.size() + " key(s), redacted]";
	}
}
