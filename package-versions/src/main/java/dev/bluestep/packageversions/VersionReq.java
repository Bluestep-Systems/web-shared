package dev.bluestep.packageversions;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

/**
 * A version requirement in Cargo's syntax, read and evaluated as Cargo's semver crate does: comparators joined by
 * commas, all of which a version must satisfy. A comparator is an operator ({@code ^}, {@code ~}, {@code =}, {@code >},
 * {@code >=}, {@code <}, {@code <=}) and a version that may leave out its minor and patch numbers ({@code 1.4}); a bare
 * version means {@code ^}. {@code "1.4"} is {@code ^1.4}: at least 1.4.0, below 2.0.0.
 *
 * <p>
 * A wildcard ({@code *}, {@code x} or {@code X}) in place of the minor or the patch leaves that number open. Without an
 * operator the comparator then matches like {@code =} with that number left out ({@code 1.2.*} is any 1.2.z); with one,
 * the operator keeps its meaning over the numbers given ({@code >=1.2.*} is {@code >=1.2}, {@code <1.2.*} is
 * {@code <1.2}). A lone {@code *} is the whole requirement or none of it: any release.
 *
 * <p>
 * A prerelease satisfies a requirement only when one of its comparators names a prerelease of the same
 * major.minor.patch: {@code ^1.2} never selects {@code 1.3.0-rc.1}, while {@code ^1.3.0-rc.1} selects it and
 * {@code 1.3.0-rc.2}. A comparator that names no prerelease compares as an empty one, which every prerelease is below,
 * so {@code =1.2} does not accept {@code 1.2.3-beta} even beside {@code >=1.2.3-alpha}.
 *
 * <p>
 * Reading is strict: a number with a leading zero, an empty or leading-zero numeric prerelease identifier, an empty
 * build identifier, a prerelease or build on an incomplete version, and anything left after a comparator but a comma are
 * refused, as Cargo refuses them.
 */
public final class VersionReq {

	/** The most comparators one requirement holds, as in Cargo. */
	private static final int MAX_COMPARATORS = 32;

	/** How a comparator reads its version. */
	private enum Op {
		EXACT, GREATER, GREATER_EQ, LESS, LESS_EQ, TILDE, CARET, WILDCARD
	}

	/** One comparator: its version's minor and patch are null when left out or left open. */
	private record Comparator(Op op, long major, @Nullable Long minor, @Nullable Long patch, List<String> pre) {

		/** Copies the identifiers. */
		Comparator {
			pre = List.copyOf(pre);
		}

		boolean matches(final SemVer v) {
			return switch (op) {
				case EXACT, WILDCARD -> exact(v);
				case GREATER -> greater(v);
				case GREATER_EQ -> exact(v) || greater(v);
				case LESS -> less(v);
				case LESS_EQ -> exact(v) || less(v);
				case TILDE -> tilde(v);
				case CARET -> caret(v);
			};
		}

		private boolean exact(final SemVer v) {
			if (v.major() != major) {
				return false;
			}
			final @Nullable Long m = minor;
			if (m != null && v.minor() != m) {
				return false;
			}
			final @Nullable Long p = patch;
			if (p != null && v.patch() != p) {
				return false;
			}
			return SemVer.comparePrerelease(v.prerelease(), pre) == 0;
		}

		/** Strictly above everything the partial version names. */
		private boolean greater(final SemVer v) {
			if (v.major() != major) {
				return v.major() > major;
			}
			final @Nullable Long m = minor;
			if (m == null) {
				return false;
			}
			if (v.minor() != m) {
				return v.minor() > m;
			}
			final @Nullable Long p = patch;
			if (p == null) {
				return false;
			}
			if (v.patch() != p) {
				return v.patch() > p;
			}
			return SemVer.comparePrerelease(v.prerelease(), pre) > 0;
		}

		private boolean less(final SemVer v) {
			if (v.major() != major) {
				return v.major() < major;
			}
			final @Nullable Long m = minor;
			if (m == null) {
				return false;
			}
			if (v.minor() != m) {
				return v.minor() < m;
			}
			final @Nullable Long p = patch;
			if (p == null) {
				return false;
			}
			if (v.patch() != p) {
				return v.patch() < p;
			}
			return SemVer.comparePrerelease(v.prerelease(), pre) < 0;
		}

		private boolean tilde(final SemVer v) {
			if (v.major() != major) {
				return false;
			}
			final @Nullable Long m = minor;
			if (m != null && v.minor() != m) {
				return false;
			}
			final @Nullable Long p = patch;
			if (p != null && v.patch() != p) {
				return v.patch() > p;
			}
			return SemVer.comparePrerelease(v.prerelease(), pre) >= 0;
		}

		private boolean caret(final SemVer v) {
			if (v.major() != major) {
				return false;
			}
			final @Nullable Long m = minor;
			if (m == null) {
				return true;
			}
			final @Nullable Long p = patch;
			if (p == null) {
				return major > 0 ? v.minor() >= m : v.minor() == m;
			}
			if (major > 0) {
				if (v.minor() != m) {
					return v.minor() > m;
				}
				if (v.patch() != p) {
					return v.patch() > p;
				}
			} else if (m > 0) {
				if (v.minor() != m) {
					return false;
				}
				if (v.patch() != p) {
					return v.patch() > p;
				}
			} else if (v.minor() != m || v.patch() != p) {
				return false;
			}
			return SemVer.comparePrerelease(v.prerelease(), pre) >= 0;
		}

		/** Whether this comparator names a prerelease of the version's major.minor.patch. */
		boolean namesPrereleaseOf(final SemVer v) {
			final @Nullable Long m = minor;
			final @Nullable Long p = patch;
			return !pre.isEmpty() && v.major() == major && m != null && v.minor() == m && p != null && v.patch() == p;
		}
	}

	private final String text;
	private final List<Comparator> comparators;

	private VersionReq(final String text, final List<Comparator> comparators) {
		this.text = text;
		this.comparators = List.copyOf(comparators);
	}

	/**
	 * @param text a requirement as a manifest writes it: {@code "1.4"}, {@code "^1.2.3"}, {@code "~1.2"}, {@code "=1.0.0"},
	 *             {@code "*"}, {@code ">=1.2, <1.5"}
	 * @return the requirement
	 * @throws IllegalArgumentException if the text is not one, as Cargo reads it
	 */
	public static VersionReq parse(final String text) {
		final String stated = text.strip();
		final Reader reader = new Reader(stated);
		if (reader.wildcard()) {
			reader.spaces();
			if (reader.atEnd()) {
				return new VersionReq(stated, List.of());
			}
			throw reader.problem(reader.peek() == ',' ? "a wildcard is the only comparator of a requirement it is in"
				: "nothing follows a lone wildcard");
		}
		final List<Comparator> comparators = new ArrayList<>();
		while (true) {
			if (comparators.size() == MAX_COMPARATORS) {
				throw reader.problem("more than " + MAX_COMPARATORS + " comparators");
			}
			comparators.add(reader.comparator());
			reader.spaces();
			if (reader.atEnd()) {
				return new VersionReq(stated, comparators);
			}
			if (reader.peek() != ',') {
				throw reader.problem("a comma or the end was expected");
			}
			reader.next();
			reader.spaces();
		}
	}

	/** Reads a requirement's text from left to right, as Cargo's parser does. */
	private static final class Reader {

		private final String text;
		private int at;

		Reader(final String text) {
			this.text = text;
		}

		boolean atEnd() {
			return at >= text.length();
		}

		char peek() {
			return text.charAt(at);
		}

		void next() {
			at++;
		}

		void spaces() {
			while (!atEnd() && peek() == ' ') {
				at++;
			}
		}

		IllegalArgumentException problem(final String what) {
			return new IllegalArgumentException("version requirement '" + text + "' is not one: " + what
				+ (atEnd() ? " (at its end)" : " (at '" + text.substring(at) + "')"));
		}

		/** Consumes a wildcard, when one is next. */
		boolean wildcard() {
			if (!atEnd() && (peek() == '*' || peek() == 'x' || peek() == 'X')) {
				at++;
				return true;
			}
			return false;
		}

		/** Consumes a dot, when one is next. */
		boolean dot() {
			if (!atEnd() && peek() == '.') {
				at++;
				return true;
			}
			return false;
		}

		Comparator comparator() {
			Op op = Op.CARET;
			boolean defaultOp = true;
			if (text.startsWith(">=", at)) {
				op = Op.GREATER_EQ;
				defaultOp = false;
				at += 2;
			} else if (text.startsWith("<=", at)) {
				op = Op.LESS_EQ;
				defaultOp = false;
				at += 2;
			} else if (!atEnd() && "=><~^".indexOf(peek()) >= 0) {
				op = switch (peek()) {
					case '=' -> Op.EXACT;
					case '>' -> Op.GREATER;
					case '<' -> Op.LESS;
					case '~' -> Op.TILDE;
					default -> Op.CARET;
				};
				defaultOp = false;
				at++;
			}
			spaces();
			final long major = number("major");
			@Nullable Long minor = null;
			@Nullable Long patch = null;
			boolean wild = false;
			if (dot()) {
				if (wildcard()) {
					wild = true;
					if (defaultOp) {
						op = Op.WILDCARD;
					}
				} else {
					minor = number("minor");
				}
			}
			if (dot()) {
				if (wildcard()) {
					if (defaultOp) {
						op = Op.WILDCARD;
					}
				} else if (wild) {
					throw problem("a number follows a wildcard");
				} else {
					patch = number("patch");
				}
			}
			List<String> pre = List.of();
			if (patch != null && !atEnd() && peek() == '-') {
				at++;
				pre = identifiers("prerelease", true);
			}
			if (patch != null && !atEnd() && peek() == '+') {
				at++;
				identifiers("build", false);
			}
			return new Comparator(op, major, minor, patch, pre);
		}

		/** A version number: digits, no leading zero, no overflow. */
		long number(final String which) {
			final int start = at;
			while (!atEnd() && peek() >= '0' && peek() <= '9') {
				at++;
			}
			if (at == start) {
				throw problem("a " + which + " version number was expected");
			}
			final String digits = text.substring(start, at);
			if (digits.length() > 1 && digits.charAt(0) == '0') {
				at = start;
				throw problem("a " + which + " version number has a leading zero");
			}
			try {
				return Long.parseLong(digits);
			} catch (final NumberFormatException ex) {
				at = start;
				throw problem("the " + which + " version number is too large");
			}
		}

		/** Dot-separated identifiers of {@code [0-9A-Za-z-]}, none empty; numeric ones without a leading zero when strict. */
		List<String> identifiers(final String which, final boolean noLeadingZero) {
			final int start = at;
			while (!atEnd() && (isIdentifierChar(peek()) || peek() == '.')) {
				at++;
			}
			final String segment = text.substring(start, at);
			final List<String> identifiers = List.of(segment.split("\\.", -1));
			for (final String identifier : identifiers) {
				if (identifier.isEmpty()) {
					at = start;
					throw problem("an empty " + which + " identifier");
				}
				if (noLeadingZero && identifier.length() > 1 && identifier.charAt(0) == '0'
					&& identifier.chars().allMatch(c -> c >= '0' && c <= '9')) {
					at = start;
					throw problem("a numeric " + which + " identifier has a leading zero");
				}
			}
			return identifiers;
		}

		private static boolean isIdentifierChar(final char c) {
			return c >= '0' && c <= '9' || c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c == '-';
		}
	}

	/**
	 * @param version a version
	 * @return whether it satisfies every comparator, a prerelease only as the class's note says
	 */
	public boolean matches(final SemVer version) {
		for (final Comparator comparator : comparators) {
			if (!comparator.matches(version)) {
				return false;
			}
		}
		return !version.isPrerelease() || comparators.stream().anyMatch(comparator -> comparator.namesPrereleaseOf(version));
	}

	/** @return the requirement as it was written, which a lock records */
	public String text() {
		return text;
	}

	@Override
	public boolean equals(final Object other) {
		return other instanceof final VersionReq req && req.text.equals(text);
	}

	@Override
	public int hashCode() {
		return text.hashCode();
	}

	@Override
	public String toString() {
		return text;
	}
}
