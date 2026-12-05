package dev.bluestep.global.dto.tenantusertoken;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Why a tenant-user token call was refused (from 6.28.0): the body of its {@code 400}, {@code 404} or {@code 409}.
 *
 * <p>Forward binding: a reason a newer app adds binds as {@link Reason#UNKNOWN} ({@link Reason#fromWire}, on any
 * mapper), which a reader treats as a refusal with nothing written.</p>
 *
 * @param reason  what stands in the way
 * @param scope   the scope the refusal is about, for {@code SCOPE_NOT_TENANT_USABLE} and an {@code INVALID_REQUEST}
 *                over a scope value; absent otherwise
 * @param message a sentence for the person, naming no user, tenant, token or secret
 */
public record TenantUserTokenRefusal(Reason reason, @Nullable String scope, String message) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public TenantUserTokenRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** {@link #scope}, as an {@code Optional}. */
	public Optional<String> optScope() {
		return Optional.ofNullable(scope);
	}

	/** One thing that stands in the way, and the status the app answers it with. */
	public enum Reason {
		/** 400: a malformed alias, an expiry not in the future, no scope, a scope outside the vocabulary, or a body
		 *  whose tenant or user is not the path's. */
		INVALID_REQUEST,
		/** 400: a scope only a global user's token may hold ({@code TokenAudience.GLOBAL_ONLY}); {@code scope}
		 *  names the first. */
		SCOPE_NOT_TENANT_USABLE,
		/** 409: the user already has a token with this alias (expired ones included, until revoked). */
		ALIAS_TAKEN,
		/** 409: the user already holds the maximum number of live tokens (50). */
		USER_TOKEN_LIMIT,
		/** 409: the tenant already holds the maximum number of live tenant-user tokens (500). */
		TENANT_TOKEN_LIMIT,
		/** 404: no such tenant. */
		TENANT_NOT_FOUND,
		/** A reason this consumer's contract does not know: what a reason added after 6.28.0 binds as. Never sent by
		 *  the app. */
		UNKNOWN;

		/**
		 * The reason a wire value names, by exact constant name; anything else, a newer reason, a number or a quoted
		 * number included, is {@link #UNKNOWN}. A creator rather than {@code @JsonEnumDefaultValue}, so that
		 * Jackson's ordinal binding can never pick a real reason, whatever the reader's mapper is configured with.
		 *
		 * @param name the wire value
		 * @return the reason
		 */
		@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
		public static Reason fromWire(String name) {
			for (Reason reason : values()) {
				if (reason.name().equals(name)) {
					return reason;
				}
			}
			return UNKNOWN;
		}
	}
}
