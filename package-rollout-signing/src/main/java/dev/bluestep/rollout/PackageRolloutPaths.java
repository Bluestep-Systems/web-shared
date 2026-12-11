package dev.bluestep.rollout;

/**
 * The paths of web-global's package-rollout surface (6.42.0), after {@code /api/v<tag>/} or the negotiated
 * {@code /api/contract/}: the segment, then each operation's own.
 */
public final class PackageRolloutPaths {

	/** The surface's segment. */
	public static final String SEGMENT = "package-rollout";

	/** {@code POST /package-rollout/package-check}: one namespace's web checks a pushed tree, tenant-free. */
	public static final String PACKAGE_CHECK = "package-check";

	/** {@code GET /package-rollout/consumers?package=}: every namespace's web asked who runs the package. */
	public static final String CONSUMERS = "consumers";

	/** The query parameter of {@link #CONSUMERS}: the package repository's name. */
	public static final String PACKAGE_PARAM = "package";

	/** {@code POST /package-rollout/{tenantId}/test}: one tenant's rollout tested as the pusher. */
	public static final String TEST = "test";

	/** {@code POST /package-rollout/{tenantId}/apply}: one tenant's rollout applied as the pusher. */
	public static final String APPLY = "apply";

	private PackageRolloutPaths() {
	}
}
