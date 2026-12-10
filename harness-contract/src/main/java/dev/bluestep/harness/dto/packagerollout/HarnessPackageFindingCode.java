package dev.bluestep.harness.dto.packagerollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Why a pushed package tree fails its tenant-free check (1.5.0): the checks the pre-flight can make without any tenant. */
public enum HarnessPackageFindingCode {

	/** The commit is not in the repository. */
	COMMIT_NOT_FOUND,

	/** The tree has no package.yaml at its root. */
	PACKAGE_YAML_MISSING,

	/** The package.yaml does not parse, or does not name or version the package. */
	PACKAGE_YAML_INVALID,

	/** A tag is not {@code v<semver>}, or its version is not the one the package.yaml states. */
	TAG_VERSION_MISMATCH,

	/** A dependency cannot be resolved, or the dependencies form a cycle. */
	DEPENDENCY_UNRESOLVABLE,

	/** A script's entrypoint is not registered in the tree. */
	ENTRYPOINT_NOT_REGISTERED,

	/** A script has no build manifest, or its build does not match the tree. */
	BUILD_MANIFEST_INVALID,

	/** A marketplace import of a script is not vendored into the tree. */
	IMPORT_NOT_VENDORED,

	/** An element runs as super and the package's name does not allow it. */
	RUN_AS_SUPER_NOT_ALLOWED,

	/**
	 * A value this reader's contract does not know: what one added after 1.5.0 binds as. Never sent by web; a reader
	 * treats it as the outcome not being known.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessPackageFindingCode fromWire(String name) {
		for (HarnessPackageFindingCode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
