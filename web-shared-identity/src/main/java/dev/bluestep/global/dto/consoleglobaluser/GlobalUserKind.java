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
 * <p>Before 6.51.0 this kind was named {@value #LEGACY_TRUE_SUPER}, and every peer before 6.51.0 binds only that name.
 * web-global and the gateway roll out separately, so 6.51.0 and 6.52.0 <b>wrote</b> {@value #LEGACY_TRUE_SUPER} and
 * <b>read</b> both names. From 6.54.0 {@link #wire()} <b>writes</b> {@code TRUE_SUPER}, which every peer from 6.51.0
 * reads, and {@link #fromWire(String)} still <b>reads</b> both, since a peer on 6.51.0 or 6.52.0 may still be writing
 * the old name while this one rolls out. A later release may stop reading the old name.</p>
 *
 * <p>Code that puts a kind in a value a peer reads (a REST body, the directory's {@code kind} query parameter,
 * web-global's queued mail parameters) uses {@link #wire()} and {@link #fromWire(String)}; {@link #valueOf(String)}
 * would refuse the old name an older peer still sends.</p>
 */
public enum GlobalUserKind {

	/** A super with no reseller key (a true-super): sees the whole fleet. Read by its old name too. */
	TRUE_SUPER,

	/** A super whose reseller key is set (named or not): restricted to that reseller. */
	RESELLER_SUPER,

	/** Not a super. */
	USER;

	/**
	 * {@link #TRUE_SUPER}'s name before 6.51.0: what 6.51.0 and 6.52.0 write for it, and what every release so far
	 * reads as it.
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
	 * The name this kind is written with: the constant's name, {@code TRUE_SUPER} included (from 6.54.0; 6.51.0 and
	 * 6.52.0 wrote {@value #LEGACY_TRUE_SUPER} for it).
	 *
	 * @return the wire name
	 */
	@JsonValue
	public String wire() {
		return name();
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
