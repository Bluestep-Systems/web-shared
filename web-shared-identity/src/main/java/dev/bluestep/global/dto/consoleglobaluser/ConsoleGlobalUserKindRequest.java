package dev.bluestep.global.dto.consoleglobaluser;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.tenantaccess.ResellerKey;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The Console's change of another account's kind (from 6.46.0, CU-1k5g91buy2y): the body of
 * {@code PUT /console-global-users/{classid}/{seqnum}/kind}. The acting fleet super rides in
 * {@code B6P-Acting-Global-User} ({@code MyAccountHeaders.ACTING_GLOBAL_USER_HEADER}) and their step-up ticket in
 * {@code B6P-Step-Up-Ticket} ({@code StepUpHeaders.STEP_UP_TICKET_HEADER}), never in the body. The answer is the
 * account's {@link ConsoleGlobalUserDetail} as it now stands.
 *
 * <p>The kind is the account's super flag and reseller together ({@link GlobalUserKind#of}), so one write moves both:
 * a reseller super to another reseller, a user to a reseller super, a fleet super to a user. Nothing else on the
 * account is reached here. Every change ends the account's sessions.</p>
 *
 * <ul>
 *   <li>Never the acting super's own account ({@link ConsoleGlobalUserWriteRefusal.Reason#SELF_MODIFICATION}).</li>
 *   <li>Into or out of {@link GlobalUserKind#FLEET_SUPER} needs ENDORSE on the acting account
 *       ({@link ConsoleGlobalUserWriteRefusal.Reason#ENDORSE_REQUIRED}). Without it a fleet super moves accounts
 *       between users and reseller supers, and between resellers.</li>
 *   <li>Into {@link GlobalUserKind#FLEET_SUPER}: only an account whose sign-in already meets a fleet super
 *       invitation's: a linked Microsoft sign-in from BlueStep's own tenant
 *       ({@link ConsoleGlobalUserWriteRefusal.Reason#FLEET_SUPER_SIGN_IN_REQUIRED}), and an address in the domain a
 *       fleet super's must be in, while one is required
 *       ({@link ConsoleGlobalUserWriteRefusal.Reason#EMAIL_DOMAIN_REQUIRED}).</li>
 *   <li>Out of {@link GlobalUserKind#FLEET_SUPER}: never the last enabled fleet super, nor the last enabled one
 *       holding ENDORSE ({@link ConsoleGlobalUserWriteRefusal.Reason#LAST_HOLDER}).</li>
 *   <li>Not an account an invitation made and is waiting to have confirmed
 *       ({@link ConsoleGlobalUserWriteRefusal.Reason#AWAITING_INVITE_CONFIRMATION}).</li>
 * </ul>
 *
 * @param expectedVersion the {@link ConsoleGlobalUser#version} the Console read the account at, unchanged; a write
 *                        against any other version is refused ({@link ConsoleGlobalUserWriteRefusal.Reason#VERSION_MISMATCH})
 * @param kind            the kind the account should be afterwards
 * @param reseller        {@link GlobalUserKind#RESELLER_SUPER}'s reseller, one web-global knows
 *                        ({@link ConsoleGlobalUserWriteRefusal.Reason#RESELLER_NOT_FOUND}); required for it and refused for
 *                        any other kind ({@link ConsoleGlobalUserWriteRefusal.Reason#RESELLER_INVALID}), as an
 *                        invitation's. A user afterwards holds no reseller
 */
public record ConsoleGlobalUserKindRequest(
		@NotBlank @Size(max = ConsoleGlobalUserDisabledRequest.MAX_VERSION) String expectedVersion,
		@NotNull GlobalUserKind kind,
		@Nullable ResellerKey reseller) {

	/** Requires the version and the kind (an omitted one binds to null whatever the null-marking says). */
	public ConsoleGlobalUserKindRequest {
		Objects.requireNonNull(expectedVersion, "expectedVersion");
		Objects.requireNonNull(kind, "kind");
	}

	/** {@link #reseller}, as an {@code Optional}. */
	public Optional<ResellerKey> optReseller() {
		return Optional.ofNullable(reseller);
	}
}
