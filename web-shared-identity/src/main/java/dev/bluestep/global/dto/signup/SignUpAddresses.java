package dev.bluestep.global.dto.signup;

import java.text.Normalizer;
import java.util.Locale;

/**
 * The one normal form of an email address (6.56.0, CU-1k5g91bvd81): stripped, Unicode NFC, then lower-cased with
 * {@link Locale#ROOT}. web-global stores bound addresses in it and keys a sign-up's codes by it
 * ({@code InviteEmails.normal} delegates here), and the gateway keys its sign-up lockout by it, so every spelling
 * web-global treats as one address (case, a Kelvin sign {@code U+212A} for {@code K}, a decomposed accent) is one
 * address to both. A static helper with no state, not a wire shape.
 */
public final class SignUpAddresses {

	private SignUpAddresses() {
	}

	/** {@code address} stripped, NFC, lower-cased with {@link Locale#ROOT}. */
	public static String normal(String address) {
		return Normalizer.normalize(address.strip(), Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
	}
}
