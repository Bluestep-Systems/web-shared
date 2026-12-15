package dev.bluestep.global.dto.consoleglobaluser;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * What kind of account a global user is, as the Console's directory filters it (from 6.17.0): decided from two
 * facts of the record alone, whether it is a super and whether it names a reseller. The one rule, so the filter
 * web-global evaluates and the {@code resellerRestricted} flag the gateway derives cannot disagree.
 *
 * <h2>The wire name of {@link #TRUE_SUPER} (6.51.0, the true-super rename)</h2>
 *
 * <p>Before 6.51.0 this kind was named {@value #LEGACY_TRUE_SUPER}, and every peer on an earlier release binds only
 * that name. web-global and the gateway roll out separately, so a peer on 6.51.0 still <b>writes</b>
 * {@value #LEGACY_TRUE_SUPER} ({@link #wire()}) and <b>reads</b> both {@code TRUE_SUPER} and
 * {@value #LEGACY_TRUE_SUPER} ({@link #fromWire(String)}). A later release writes {@code TRUE_SUPER}, once every
 * reader is on 6.51.0 or later; a release after that may stop reading the old name.</p>
 *
 * <p><b>{@link #name()} changed meaning.</b> It answers {@code TRUE_SUPER} for the true-super from 6.51.0. Code that
 * puts a kind in any value a peer before 6.51.0 reads (a REST body, the directory's {@code kind} query parameter,
 * web-global's queued mail parameters) uses {@link #wire()} and {@link #fromWire(String)}, never {@link #name()} and
 * {@link #valueOf(String)}. A column only web-global reads (its {@code global_user_invite.kind}) is web-global's to
 * switch, separately.</p>
 */
public enum GlobalUserKind {

	/** A super with no reseller key (a true-super): sees the whole fleet. Written {@value #LEGACY_TRUE_SUPER} for now. */
	TRUE_SUPER,

	/** A super whose reseller key is set (named or not): restricted to that reseller. */
	RESELLER_SUPER,

	/** Not a super. */
	USER;

	/**
	 * {@link #TRUE_SUPER}'s name before 6.51.0: what this release writes for it, and what every release reads as it.
	 */
	public static final String LEGACY_TRUE_SUPER = "FLEET_SUPER";

	/**
	 * The kind of an account.
	 *
	 * @param superUser   whether the account is a super
	 * @param hasReseller whether the account's reseller key is set, whether or not web-global can name the reseller
	 */
	public static GlobalUserKind of(boolean superUser, boolean hasReseller) {
		if (!superUser) {
			return USER;
		}
		return hasReseller ? RESELLER_SUPER : TRUE_SUPER;
	}

	/**
	 * The name this kind is written with: {@value #LEGACY_TRUE_SUPER} for {@link #TRUE_SUPER}, which every reader
	 * before 6.51.0 binds, and the constant's name for the others.
	 *
	 * @return the wire name
	 */
	@JsonValue
	public String wire() {
		return this == TRUE_SUPER ? LEGACY_TRUE_SUPER : name();
	}

	/**
	 * The kind a wire name names: a constant's exact name, or {@value #LEGACY_TRUE_SUPER} for {@link #TRUE_SUPER}.
	 *
	 * @param name the wire name
	 * @return the kind
	 * @throws IllegalArgumentException any other name, case and spaces included
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static GlobalUserKind fromWire(String name) {
		if (LEGACY_TRUE_SUPER.equals(name)) {
			return TRUE_SUPER;
		}
		for (GlobalUserKind kind : values()) {
			if (kind.name().equals(name)) {
				return kind;
			}
		}
		throw new IllegalArgumentException("no global-user kind is named " + name);
	}
}
