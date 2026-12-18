package dev.bluestep.global.dto.myaccount;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.Size;

/**
 * {@code POST /my-account/linked-accounts/{id}/removal} (6.61.0, CU-1k5g91bvd89): the acting account removes one of its
 * own linked identities, named in the path by its
 * {@link dev.bluestep.global.dto.consoleglobaluser.ConsoleLinkedAccount#id}, behind a step-up ticket
 * ({@code B6P-Step-Up-Ticket}). Another identity must remain. Answered {@code 200} {@link MySignInsChanged}.
 *
 * <p>Refused ({@link MyAccountWriteRefusal}) as {@link MyAccountWriteRefusal.Reason#LINKED_ACCOUNT_NOT_FOUND} when the
 * account carries no identity with that id; {@link MyAccountWriteRefusal.Reason#LAST_SIGN_IN} when it is the last one
 * (a password the account no longer signs in with does not count: the way off the last identity is
 * {@link MyPasswordInsteadRequest}); {@link MyAccountWriteRefusal.Reason#SIGN_IN_IN_USE} when it is of the provider this
 * session signed in with; {@link MyAccountWriteRefusal.Reason#SIGN_IN_CHANGE_NOT_ALLOWED} for a kind whose sign-in is
 * bound; {@link MyAccountWriteRefusal.Reason#LINKED_ACCOUNTS_UNREADABLE} when the account's stored identities cannot all
 * be read.</p>
 *
 * @param sessionProvider the provider this session signed in with ({@code microsoft}, {@code google}), which the
 *                        gateway knows and web-global does not; absent for a password session, and then left off the
 *                        wire
 */
public record MySignInRemovalRequest(
		@JsonInclude(JsonInclude.Include.NON_NULL) @Size(max = MyLinkRequest.MAX_PROVIDER) @Nullable String sessionProvider) {

	/** {@link #sessionProvider}, as an {@code Optional}: empty for a password session. */
	public Optional<String> optSessionProvider() {
		return Optional.ofNullable(sessionProvider);
	}
}
