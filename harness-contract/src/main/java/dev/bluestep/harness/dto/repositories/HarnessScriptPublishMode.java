package dev.bluestep.harness.dto.repositories;

import com.fasterxml.jackson.annotation.JsonCreator;

/** How a script publishes (web's {@code PublishMode}); only a {@link HarnessRepositoryKind#SCRIPT} row carries one. */
public enum HarnessScriptPublishMode {

	/** Publishing copies {@code draft/} to {@code snapshot/} through WebDAV; the forge holds a best-effort mirror. */
	WEBDAV,

	/** Publishing flows only through the git publish gate; the forge repository is the source. */
	GIT,

	/** The source belongs to a marketplace package; the tenant has no repository for the script. */
	MARKETPLACE,

	/**
	 * A value this reader's contract does not know: what one added after the repositories wire's first version binds
	 * as. Never sent by web; a reader treats it as the value not being known, and web refuses it in a request.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessScriptPublishMode fromWire(String name) {
		for (HarnessScriptPublishMode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
