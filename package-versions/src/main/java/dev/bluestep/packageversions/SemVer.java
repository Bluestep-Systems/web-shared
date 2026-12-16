package dev.bluestep.packageversions;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A semantic version ({@code 1.4.0}, {@code 2.0.0-rc.1}), ordered as semver.org orders them: by major, minor and patch,
 * then a prerelease below its release, prerelease identifiers one by one (numbers below text, numbers by value). Build
 * metadata ({@code +abc}) is kept for display and never compared.
 *
 * @param major      the major number
 * @param minor      the minor number
 * @param patch      the patch number
 * @param prerelease the dot-separated prerelease identifiers; empty for a release
 * @param build      the build metadata, or empty
 */
public record SemVer(long major, long minor, long patch, List<String> prerelease, String build)
		implements Comparable<SemVer> {

	/** The prefix of a marketplace tag: the tag of version 1.4.0 is {@code v1.4.0}. */
	public static final String TAG_PREFIX = "v";

	private static final Pattern PARSE = Pattern.compile("(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)"
		+ "(?:-([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?(?:\\+([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?");

	private static final Pattern NUMBER = Pattern.compile("\\d+");

	/** Copies the identifiers. */
	public SemVer {
		prerelease = List.copyOf(prerelease);
	}

	/**
	 * @param text a full version: three numbers, then an optional prerelease and build
	 * @return the version; empty when the text is not one
	 */
	public static Optional<SemVer> parse(final String text) {
		final Matcher matcher = PARSE.matcher(text);
		if (!matcher.matches()) {
			return Optional.empty();
		}
		final List<String> pre = matcher.group(4) == null ? List.of() : List.of(matcher.group(4).split("\\."));
		for (final String identifier : pre) {
			if (NUMBER.matcher(identifier).matches() && identifier.length() > 1 && identifier.startsWith("0")) {
				return Optional.empty();
			}
		}
		try {
			return Optional.of(new SemVer(Long.parseLong(matcher.group(1)), Long.parseLong(matcher.group(2)),
				Long.parseLong(matcher.group(3)), pre, matcher.group(5) == null ? "" : matcher.group(5)));
		} catch (final NumberFormatException ex) {
			return Optional.empty();
		}
	}

	/**
	 * @param tag a tag name
	 * @return the version it names ({@code v1.4.0}); empty when the tag is not {@code v} and a version
	 */
	public static Optional<SemVer> ofTag(final String tag) {
		return tag.startsWith(TAG_PREFIX) ? parse(tag.substring(TAG_PREFIX.length())) : Optional.empty();
	}

	/** @return whether it is a prerelease */
	public boolean isPrerelease() {
		return !prerelease.isEmpty();
	}

	/** @return the tag that names this version */
	public String tag() {
		return TAG_PREFIX + this;
	}

	@Override
	public int compareTo(final SemVer other) {
		int result = Long.compare(major, other.major);
		if (result == 0) {
			result = Long.compare(minor, other.minor);
		}
		if (result == 0) {
			result = Long.compare(patch, other.patch);
		}
		return result == 0 ? comparePrerelease(prerelease, other.prerelease) : result;
	}

	/** Prerelease identifier lists as semver.org orders them; a release (empty) is above any prerelease. */
	static int comparePrerelease(final List<String> left, final List<String> right) {
		if (left.isEmpty() || right.isEmpty()) {
			return Boolean.compare(left.isEmpty(), right.isEmpty());
		}
		for (int i = 0; i < Math.min(left.size(), right.size()); i++) {
			final String a = left.get(i);
			final String b = right.get(i);
			final boolean aNumber = NUMBER.matcher(a).matches();
			final boolean bNumber = NUMBER.matcher(b).matches();
			final int result;
			if (aNumber && bNumber) {
				result = new BigInteger(a).compareTo(new BigInteger(b));
			} else if (aNumber || bNumber) {
				result = aNumber ? -1 : 1;
			} else {
				result = a.compareTo(b);
			}
			if (result != 0) {
				return result;
			}
		}
		return Integer.compare(left.size(), right.size());
	}

	/** Two versions are equal when they order equal: build metadata is not compared. */
	@Override
	public boolean equals(final Object other) {
		return other instanceof final SemVer version && compareTo(version) == 0;
	}

	@Override
	public int hashCode() {
		return List.of(major, minor, patch, prerelease).hashCode();
	}

	@Override
	public String toString() {
		final StringBuilder text = new StringBuilder().append(major).append('.').append(minor).append('.').append(patch);
		if (!prerelease.isEmpty()) {
			text.append('-').append(String.join(".", prerelease));
		}
		if (!build.isEmpty()) {
			text.append('+').append(build);
		}
		return text.toString();
	}
}
