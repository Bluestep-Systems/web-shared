package dev.bluestep.global.dto.globaluserinvite;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.consoleglobaluser.GlobalUserKind;
import dev.bluestep.global.dto.tenantaccess.ResellerKey;

/**
 * {@code GET /console-global-user-invites/options} (6.30.0, CU-1k5g91btxjk): what the acting account may invite now, as
 * web-global's invite policy answers it. Drives the Console's "Add global user" choices.
 *
 * @param kinds        the kinds it may invite; empty: no inviting at all
 * @param emailDomains for each kind that binds its address to a domain, the domain
 * @param resellers    the resellers it may invite a RESELLER_SUPER for
 * @param phoneKinds   6.32.0 (CU-1k5g91btxx4): for each kind in {@code kinds}, whether a create gives a phone; absent
 *                     from a 6.30.0 answer, where every kind but FLEET_SUPER requires one
 */
public record GlobalUserInviteOptions(List<GlobalUserKind> kinds, List<InviteKindEmailDomain> emailDomains,
		List<ResellerKey> resellers,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable List<InviteKindPhone> phoneKinds) {

	/** Copies the lists. */
	public GlobalUserInviteOptions {
		kinds = List.copyOf(kinds);
		emailDomains = List.copyOf(emailDomains);
		resellers = List.copyOf(resellers);
		phoneKinds = phoneKinds == null ? null : List.copyOf(phoneKinds);
	}

	/** The 6.30.0 answer: no {@link #phoneKinds}. */
	public GlobalUserInviteOptions(List<GlobalUserKind> kinds, List<InviteKindEmailDomain> emailDomains,
			List<ResellerKey> resellers) {
		this(kinds, emailDomains, resellers, null);
	}

	/** {@link #phoneKinds}, as an {@code Optional}. */
	public Optional<List<InviteKindPhone>> optPhoneKinds() {
		return Optional.ofNullable(phoneKinds);
	}

	/**
	 * What a create gives for {@code kind}'s phone: {@link #phoneKinds}' entry, or for a 6.30.0 answer (none), REFUSED for
	 * a fleet super and REQUIRED for every other kind.
	 *
	 * @param kind the kind
	 * @return the requirement
	 */
	public InvitePhoneRequirement phoneFor(GlobalUserKind kind) {
		if (phoneKinds == null) {
			return kind == GlobalUserKind.FLEET_SUPER ? InvitePhoneRequirement.REFUSED : InvitePhoneRequirement.REQUIRED;
		}
		return phoneKinds.stream().filter(entry -> entry.kind() == kind).map(InviteKindPhone::requirement).findFirst()
				.orElse(InvitePhoneRequirement.UNKNOWN);
	}
}
