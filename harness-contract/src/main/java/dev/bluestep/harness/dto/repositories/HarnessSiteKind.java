package dev.bluestep.harness.dto.repositories;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What kind of site a tenant's site record is (1.8.0). Only {@code GIT} sites take a deploy. */
public enum HarnessSiteKind {

	/** A BlueStep One site. */
	ONE,

	/** A web site (a BlueStep Web site). */
	WEB,

	/** A GitSite (Console's Custom App): the only kind {@code deploy-gitsite} accepts. */
	GIT,

	/**
	 * A value this reader's contract does not know: what one added after the sites read's first version binds as. Never
	 * sent by web; a reader treats it as a site of an unknown kind, never as a deploy target.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessSiteKind fromWire(String name) {
		for (HarnessSiteKind value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
