package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The new tenant's site host (1.3.0): {@code <prefix>.<suffix>}. web-global lowercases the prefix and picks the suffix
 * (the reseller's default domain, else the namespace's); web checks both again before it queues anything.
 *
 * @param prefix the host's first labels, web's site-prefix rule ({@link #PREFIX_PATTERN}), at most {@value #MAX_PREFIX}
 *               characters ({@link #MAX_PREFIX} says why)
 * @param suffix the domain the host is built under, lowercase, without a leading dot ({@link #SUFFIX_PATTERN})
 */
public record HarnessTenantDomain(
		@NotNull @Size(max = MAX_PREFIX) @Pattern(regexp = PREFIX_PATTERN) String prefix,
		@NotNull @Pattern(regexp = SUFFIX_PATTERN) String suffix) {

	/**
	 * A host prefix, web's {@code SiteDomainPrefix} rule (web-shared's {@code DomainPrefix.PREFIX_PATTERN}): 1 to 64
	 * characters of lowercase letters, digits, {@code .} and {@code -}, in dot-separated labels that are never empty,
	 * never start or end with a hyphen, and are at most 63 long.
	 */
	public static final String PREFIX_PATTERN = "(?=.{1,64}$)"
		+ "[a-z0-9]([-a-z0-9]{0,61}[a-z0-9])?(\\.[a-z0-9]([-a-z0-9]{0,61}[a-z0-9])?)*";

	/**
	 * A domain suffix, a host name as web-shared's {@code DomainHost.HOST_PATTERN} spells one: lowercase, at most 253
	 * characters, two or more labels as {@link #PREFIX_PATTERN}'s, the last not all digits.
	 */
	public static final String SUFFIX_PATTERN = "(?=.{1,253}$)(?=.*\\.[-a-z0-9]*[a-z][-a-z0-9]*$)"
		+ "[a-z0-9]([-a-z0-9]{0,61}[a-z0-9])?(\\.[a-z0-9]([-a-z0-9]{0,61}[a-z0-9])?)+";

	/**
	 * The longest prefix a provisioned tenant may have: 20, not the site rule's 64, because a new tenant still gets a
	 * legacy {@code global.association} row (web-global's tenant-write triggers), whose {@code domainprefix} column is
	 * {@code character varying(20)}, so a longer prefix would fail at insert. It rises when that table is archived. A
	 * longer one is refused {@code INVALID_REQUEST}, the message naming the prefix.
	 */
	public static final int MAX_PREFIX = 20;

	/** The longest host, a DNS name's limit. */
	public static final int MAX_HOST = 253;

	/** Requires both. */
	public HarnessTenantDomain {
		Objects.requireNonNull(prefix, "prefix");
		Objects.requireNonNull(suffix, "suffix");
	}

	/**
	 * The host as web makes it.
	 *
	 * @return {@code prefix + "." + suffix}
	 */
	public String host() {
		return prefix + "." + suffix;
	}

	/**
	 * Whether the whole host fits a DNS name.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it is at most {@value #MAX_HOST} characters
	 */
	@JsonIgnore
	@AssertTrue(message = "the host is at most 253 characters")
	public boolean isHostWithinLimit() {
		return host().length() <= MAX_HOST;
	}
}
