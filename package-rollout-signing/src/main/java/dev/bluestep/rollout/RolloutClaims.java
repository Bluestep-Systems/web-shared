package dev.bluestep.rollout;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import dev.bluestep.harness.dto.packagerollout.HarnessPackageName;
import dev.bluestep.harness.dto.packagerollout.HarnessPackageTag;
import dev.bluestep.harness.dto.packagerollout.HarnessPackageTagAt;
import dev.bluestep.harness.dto.packagerollout.HarnessRolloutId;
import dev.bluestep.harness.dto.packagerollout.HarnessSetName;

/**
 * What the gateway vouches for on one call to web-global's package-rollout surface (R-106): which call (the operation
 * and, for a tenant's test or apply, the tenant and the selected sets), who pushed, with which token, to which package,
 * which commit and tags, as which pending push, and until when. The gateway signs them
 * ({@link RolloutSignatures#sign}); web-global accepts a call only for what they say.
 *
 * <p><b>Canonical encoding</b> ({@link #encode()}): UTF-8 lines, each ending {@code \n}, in this fixed order:</p>
 * <pre>
 * b6p-package-rollout-claims/1
 * operation=&lt;check|consumers|test|apply&gt;
 * tenant=U&lt;seqnum&gt;          (test and apply only, exactly once)
 * set=&lt;set name&gt;            (test and apply only, zero or more, ascending, each once; none = every set)
 * pusher=&lt;classid&gt;:&lt;seqnum&gt;
 * token=&lt;128 hex&gt;
 * repo=&lt;package name&gt;
 * commit=&lt;40 hex&gt;
 * tag=&lt;tag&gt; &lt;40 hex&gt;        (zero or more, ascending by tag, each tag once)
 * pending=&lt;rollout id&gt;
 * issued=&lt;epoch seconds&gt;
 * expires=&lt;epoch seconds&gt;
 * </pre>
 * <p>Every value is held to a pattern with no space (but the one separating a tag from its commit), {@code =} or line
 * break, but a set name, which may hold spaces and {@code =} and is read to the end of its line (no line break: the
 * harness refuses control characters in one), so the encoding is unambiguous and one set of claims has exactly one encoding. {@link #decode} is strict: any
 * other line, order, duplicate or trailing byte is refused. web-global verifies the MAC over the bytes it received and
 * only then decodes them, so the two sides never need to re-encode alike; the canonical form is what keeps a gateway
 * from signing two spellings of one claim.</p>
 *
 * <p>These are a person's claims. The gateway's system read claim, which names no person, is another kind with its own
 * first line ({@link SystemReadClaims}), so {@link #decode} refuses it.</p>
 *

 * @param call      which call: the operation, and for a tenant's call the tenant and the sets
 * @param pusher    the global user who pushed, keyed as web-global keys it (classid 222222, seqnum negative)
 * @param token     the hash of the token they pushed with
 * @param repo      the marketplace package repository pushed to
 * @param commit    the pending commit
 * @param tags      the version tags the push adds, each with the commit it points at, ascending by tag, each once
 * @param pendingId the gateway's id of the push (its pending ref's id), the rollout id web writes in each history
 * @param issuedAt  when the gateway signed, whole seconds
 * @param expiresAt after which web-global refuses the claims, whole seconds, after {@code issuedAt}
 */
public record RolloutClaims(RolloutCall call, GlobalUserKey pusher, PusherTokenHash token, HarnessPackageName repo,
		HarnessCommitSha commit, List<HarnessPackageTagAt> tags, HarnessRolloutId pendingId, Instant issuedAt,
		Instant expiresAt) {

	/** The first line: the format and its version. */
	public static final String FORMAT = "b6p-package-rollout-claims/1";

	/** The longest encoding {@link #decode} reads, in bytes: far beyond any push's tags. */
	public static final int MAX_ENCODED_BYTES = 8 * 1024;

	private static final Comparator<HarnessPackageTagAt> BY_TAG = Comparator.comparing(tag -> tag.tag().value());

	/**
	 * Requires every component, a global user's key (classid {@value HarnessActingUser#GLOBAL_USER_CLASSID}, seqnum
	 * negative), tags each named once, and an expiry after the issue; sorts the tags and truncates both instants to whole
	 * seconds, so the claims and their encoding are one-to-one.
	 */
	public RolloutClaims {
		Objects.requireNonNull(call, "call");
		Objects.requireNonNull(pusher, "pusher");
		Objects.requireNonNull(token, "token");
		Objects.requireNonNull(repo, "repo");
		Objects.requireNonNull(commit, "commit");
		Objects.requireNonNull(pendingId, "pendingId");
		Objects.requireNonNull(issuedAt, "issuedAt");
		Objects.requireNonNull(expiresAt, "expiresAt");
		if (pusher.classid() != HarnessActingUser.GLOBAL_USER_CLASSID || pusher.seqnum() >= 0) {
			throw new IllegalArgumentException("the pusher is not a global user's key");
		}
		List<HarnessPackageTagAt> sorted = new ArrayList<>(tags);
		sorted.forEach(tag -> Objects.requireNonNull(tag, "tag"));
		sorted.sort(BY_TAG);
		for (int i = 1; i < sorted.size(); i++) {
			if (sorted.get(i - 1).tag().equals(sorted.get(i).tag())) {
				throw new IllegalArgumentException("a tag is named twice");
			}
		}
		tags = List.copyOf(sorted);
		issuedAt = issuedAt.truncatedTo(ChronoUnit.SECONDS);
		expiresAt = expiresAt.truncatedTo(ChronoUnit.SECONDS);
		if (!expiresAt.isAfter(issuedAt)) {
			throw new IllegalArgumentException("the claims expire before they are issued");
		}
	}

	/**
	 * The pusher as the harness's wire names them: web-global's negative seqnum carried as its magnitude.
	 *
	 * @return the acting user a rollout request must name
	 */
	public HarnessActingUser actingUser() {
		return new HarnessActingUser(pusher.classid(), -pusher.seqnum());
	}

	/**
	 * Whether {@code requested} are exactly the claimed tags, in any order.
	 *
	 * @param requested the tags a request names
	 * @return whether they are the same set of (tag, commit) pairs
	 */
	public boolean claimsTags(List<HarnessPackageTagAt> requested) {
		Set<HarnessPackageTagAt> asked = Set.copyOf(requested);
		return asked.size() == requested.size() && asked.equals(Set.copyOf(tags));
	}

	/**
	 * For a log line: the call, pusher, package, commit, tags and pending id. Never the token hash.
	 */
	@Override
	public String toString() {
		return "RolloutClaims[call=" + call + ", pusher=" + pusher + ", repo=" + repo.value() + ", commit="
				+ commit.value() + ", tags="
				+ tags.stream().map(tag -> tag.tag().value()).collect(Collectors.joining(",", "[", "]"))
				+ ", pendingId=" + pendingId.value() + ", issuedAt=" + issuedAt + ", expiresAt=" + expiresAt + "]";
	}

	/**
	 * The canonical encoding (see the type's description).
	 *
	 * @return the UTF-8 bytes the gateway signs
	 */
	public byte[] encode() {
		StringBuilder out = new StringBuilder(256).append(FORMAT).append('\n');
		line(out, Field.OPERATION, call.operationName());
		if (call instanceof RolloutCall.InTenant inTenant) {
			line(out, Field.TENANT, inTenant.tenant().value());
			for (HarnessSetName set : inTenant.sets()) {
				line(out, Field.SET, set.value());
			}
		}
		line(out, Field.PUSHER, pusher.classid() + ":" + pusher.seqnum());
		line(out, Field.TOKEN, token.value());
		line(out, Field.REPO, repo.value());
		line(out, Field.COMMIT, commit.value());
		for (HarnessPackageTagAt tag : tags) {
			line(out, Field.TAG, tag.tag().value() + " " + tag.commit().value());
		}
		line(out, Field.PENDING, pendingId.value());
		line(out, Field.ISSUED, Long.toString(issuedAt.getEpochSecond()));
		line(out, Field.EXPIRES, Long.toString(expiresAt.getEpochSecond()));
		return out.toString().getBytes(StandardCharsets.UTF_8);
	}

	/**
	 * Reads the canonical encoding back, strictly.
	 *
	 * @param encoded the bytes, as signed
	 * @return the claims
	 * @throws IllegalArgumentException when the bytes are not exactly one canonical encoding: too long, a line out of
	 *                                  place, missing, repeated or unknown, a value its type refuses, tags out of
	 *                                  order, or anything after the last line
	 */
	public static RolloutClaims decode(byte[] encoded) {
		if (encoded.length > MAX_ENCODED_BYTES) {
			throw new IllegalArgumentException("the claims are too long");
		}
		String text = new String(encoded, StandardCharsets.UTF_8);
		if (!text.endsWith("\n")) {
			throw new IllegalArgumentException("the claims do not end with a line break");
		}
		Lines lines = new Lines(text.substring(0, text.length() - 1).split("\n", -1));
		if (!FORMAT.equals(lines.next())) {
			throw new IllegalArgumentException("not the claims' format");
		}
		RolloutCall call = callOf(lines);
		GlobalUserKey pusher = pusherOf(lines.value(Field.PUSHER));
		PusherTokenHash token = new PusherTokenHash(lines.value(Field.TOKEN));
		HarnessPackageName repo = new HarnessPackageName(lines.value(Field.REPO));
		HarnessCommitSha commit = new HarnessCommitSha(lines.value(Field.COMMIT));
		List<HarnessPackageTagAt> tags = new ArrayList<>();
		while (lines.peekIs(Field.TAG)) {
			HarnessPackageTagAt tag = tagOf(lines.value(Field.TAG));
			if (!tags.isEmpty() && BY_TAG.compare(tags.getLast(), tag) >= 0) {
				throw new IllegalArgumentException("the tags are not in ascending order, each once");
			}
			tags.add(tag);
		}
		HarnessRolloutId pendingId = new HarnessRolloutId(lines.value(Field.PENDING));
		Instant issuedAt = Instant.ofEpochSecond(secondsOf(lines.value(Field.ISSUED)));
		Instant expiresAt = Instant.ofEpochSecond(secondsOf(lines.value(Field.EXPIRES)));
		lines.requireEnd();
		return new RolloutClaims(call, pusher, token, repo, commit, tags, pendingId, issuedAt, expiresAt);
	}

	private static void line(StringBuilder out, Field field, String value) {
		out.append(field.key).append('=').append(value).append('\n');
	}

	private static RolloutCall callOf(Lines lines) {
		String operation = lines.value(Field.OPERATION);
		for (RolloutCall.PackageOperation candidate : RolloutCall.PackageOperation.values()) {
			if (candidate.wireName().equals(operation)) {
				return new RolloutCall.OfPackage(candidate);
			}
		}
		for (RolloutCall.TenantOperation candidate : RolloutCall.TenantOperation.values()) {
			if (candidate.wireName().equals(operation)) {
				RolloutTenant tenant = new RolloutTenant(lines.value(Field.TENANT));
				List<HarnessSetName> sets = new ArrayList<>();
				while (lines.peekIs(Field.SET)) {
					HarnessSetName set = new HarnessSetName(lines.value(Field.SET));
					if (!sets.isEmpty() && RolloutCall.InTenant.byName().compare(sets.getLast(), set) >= 0) {
						throw new IllegalArgumentException("the sets are not in ascending order, each once");
					}
					sets.add(set);
				}
				return new RolloutCall.InTenant(candidate, tenant, sets);
			}
		}
		throw new IllegalArgumentException("not an operation of the surface");
	}

	private static GlobalUserKey pusherOf(String value) {
		int colon = value.indexOf(':');
		if (colon < 0 || !value.matches("^[1-9][0-9]{0,18}:-[1-9][0-9]{0,18}$")) {
			throw new IllegalArgumentException("not a global user's key");
		}
		return new GlobalUserKey(Long.parseLong(value.substring(0, colon)), Long.parseLong(value.substring(colon + 1)));
	}

	private static HarnessPackageTagAt tagOf(String value) {
		int space = value.indexOf(' ');
		if (space < 0 || value.indexOf(' ', space + 1) >= 0) {
			throw new IllegalArgumentException("not a tag and its commit");
		}
		return new HarnessPackageTagAt(new HarnessPackageTag(value.substring(0, space)),
				new HarnessCommitSha(value.substring(space + 1)));
	}

	/** A time on a claims line: epoch seconds, no sign, no leading zero; shared with {@link SystemReadClaims}. */
	static long secondsOf(String value) {
		if (!value.matches("^(0|[1-9][0-9]{0,11})$")) {
			throw new IllegalArgumentException("not a time in epoch seconds");
		}
		return Long.parseLong(value);
	}

	/** The keyed lines, in their order. */
	private enum Field {
		OPERATION("operation"), TENANT("tenant"), SET("set"), PUSHER("pusher"), TOKEN("token"), REPO("repo"),
		COMMIT("commit"), TAG("tag"), PENDING("pending"),
		ISSUED("issued"), EXPIRES("expires");

		final String key;

		Field(String key) {
			this.key = key;
		}
	}

	/** A cursor over the lines. */
	private static final class Lines {

		private final String[] lines;
		private int at;

		Lines(String[] lines) {
			this.lines = lines;
		}

		String next() {
			if (at >= lines.length) {
				throw new IllegalArgumentException("the claims end early");
			}
			return lines[at++];
		}

		boolean peekIs(Field field) {
			return at < lines.length && lines[at].startsWith(field.key + "=");
		}

		String value(Field field) {
			String line = next();
			String prefix = field.key + "=";
			if (!line.startsWith(prefix)) {
				throw new IllegalArgumentException("expected the " + field.key + " line");
			}
			return line.substring(prefix.length());
		}

		void requireEnd() {
			if (at != lines.length) {
				throw new IllegalArgumentException("the claims carry more lines than they may");
			}
		}
	}
}
