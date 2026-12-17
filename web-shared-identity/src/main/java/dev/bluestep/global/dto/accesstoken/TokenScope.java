package dev.bluestep.global.dto.accesstoken;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/**
 * What an access token may be used for. Stored in {@code global.access_token.scopes} (text[]) and carried on the
 * wire by {@link #wire()}. A value outside this set is ignored by every reader: it grants nothing.
 *
 * <h2>Every scope after {@code mcp} is namespaced</h2>
 *
 * <p>Each spelling but {@link #MCP}'s is {@code <namespace>:<action>}, and <b>every scope a later release adds
 * must contain {@code ':'}</b>. web-global reads a token whose stored values name no scope of this enum as a
 * pre-scope (legacy) token holding exactly {@code mcp}, but only when none of its values contains {@code ':'}
 * (free text such as web's {@code vicarious}). A namespaced value it does not know, such as {@code future:read},
 * is a scope from a newer release, so an older reader grants that token nothing rather than {@code mcp}. A new
 * un-namespaced spelling would instead read as {@code mcp} to every older reader: tenant-host sign-in for a token
 * minted for something else.</p>
 *
 * <h2>Audience (from 6.28.0)</h2>
 *
 * <p>Each scope carries a {@link TokenAudience}: whether a token owned by a tenant's own user may hold it
 * ({@link TokenAudience#BOTH}) or only a global user's may ({@link TokenAudience#GLOBAL_ONLY}). The gateway-only
 * scopes are global-only; {@code mcp}, {@code kb:read}, {@code kb:push} and the tenant-host scopes 6.28.0 adds are
 * for both. A scope's audience says who may hold it, not where it is honoured: a global user's token holding a
 * tenant-host scope is honoured at tenant hosts too.</p>
 *
 * <h2>Confined and unconfined tokens</h2>
 *
 * <p>Data access is always the owner's own grants; a scope only removes surfaces. A token holding {@code mcp} is
 * unconfined: everything the owner can do signed in, except what needs an interactive sign-in. A token without it
 * is confined to the surfaces its other scopes name, and refused everywhere else.</p>
 */
public enum TokenScope {
	/** Everything the owner can do signed in, except what needs an interactive sign-in: MCP through the gateway's
	 *  /mcp and a tenant host's, and Bearer b6pt_ authentication at tenant hosts (the monolith). Every token minted
	 *  before 6.4.0 holds exactly this. */
	MCP("mcp", TokenAudience.BOTH),
	/** Fetch/clone knowledge-base repos (global and vouched tenant) and read the KB REST surface, the gateway's
	 *  and, from 6.28.0, a tenant host's {@code GET /api/v1/knowledge-bases/**}. */
	KB_READ("kb:read", TokenAudience.BOTH),
	/** Push to a KB's live branch (on top of the per-KB manager/vouch check), and from 6.28.0 a tenant host's
	 *  non-GET {@code /api/v1/knowledge-bases/**}. */
	KB_PUSH("kb:push", TokenAudience.BOTH),
	/** Rewrite a KB's history: a force push or a ref deletion on a KB repo. One of three conditions, all required:
	 *  the token's owner is a super, holds an unrevoked history-manager grant from another super (both read
	 *  together as {@code GlobalUserAccessResponse.historyManager}), and the token carries this scope. Never granted
	 *  by a migration or by the legacy rule; minted only for an owner who is a history manager. */
	KB_REWRITE("kb:rewrite", TokenAudience.GLOBAL_ONLY),
	/** Fetch/clone marketplace repos and read the registry REST surface. */
	REGISTRY_READ("registry:read", TokenAudience.GLOBAL_ONLY),
	/** Reserved: marketplace push is refused at the proxy in release 1 whatever the scope. */
	REGISTRY_PUSH("registry:push", TokenAudience.GLOBAL_ONLY),
	/** Self-service token management, /api/v1/tokens (TK1). */
	TOKENS_SELF("tokens:self", TokenAudience.GLOBAL_ONLY),
	/** Manage global knowledge bases through the gateway (from 6.8.0): register, retitle, move the live branch,
	 *  delete (rename and archive the repo), connect and disconnect tenants. The token's owner must also be a
	 *  super; the scope alone permits nothing. */
	KB_MANAGE("kb:manage", TokenAudience.GLOBAL_ONLY),
	/** Purge a deleted global knowledge base's archived repo from the forge, irreversibly (from 6.8.0). Like
	 *  {@link #KB_REWRITE}, one of three conditions, all required: the token's owner is a super, holds an unrevoked
	 *  history-manager grant from another super, and the token carries this scope. {@code kb:rewrite} does not imply
	 *  it, nor it {@code kb:rewrite}. Never granted by a migration or by the legacy rule. */
	KB_PURGE("kb:purge", TokenAudience.GLOBAL_ONLY),
	/** A tenant host's {@code /gql} {@code Query} root fields (from 6.28.0). */
	GQL_READ("gql:read", TokenAudience.BOTH),
	/** A tenant host's {@code /gql} {@code Mutation} root fields (from 6.28.0). Does not imply {@link #GQL_READ}. */
	GQL_WRITE("gql:write", TokenAudience.BOTH),
	/** A tenant host's {@code /data/*} script endpoints, which run as the owner (from 6.28.0). */
	ENDPOINTS_CALL("endpoints:call", TokenAudience.BOTH),
	/** A tenant host's {@code POST /api/v1/uploads/**} (from 6.28.0). */
	UPLOADS_WRITE("uploads:write", TokenAudience.BOTH),
	/** A tenant host's {@code GET /api/v1/emails/**} (from 6.28.0). */
	EMAILS_READ("emails:read", TokenAudience.BOTH),
	/** A tenant host's non-GET {@code /api/v1/emails/**} (from 6.28.0). Does not imply {@link #EMAILS_READ}. */
	EMAILS_WRITE("emails:write", TokenAudience.BOTH),
	/** A tenant host's {@code GET /api/v1/git/**}, and on its {@code /git/**} the refs and
	 *  {@code git-upload-pack} (from 6.28.0). */
	GIT_READ("git:read", TokenAudience.BOTH),
	/** A tenant host's non-GET {@code /api/v1/git/**}, and on its {@code /git/**} {@code git-receive-pack}
	 *  (from 6.28.0). Does not imply {@link #GIT_READ}. */
	GIT_PUSH("git:push", TokenAudience.BOTH),
	/** A tenant host's {@code GET /api/v1/feedback/**}, subscriptions included (from 6.28.0). */
	FEEDBACK_READ("feedback:read", TokenAudience.BOTH),
	/** A tenant host's non-GET {@code /api/v1/feedback/**}, subscriptions included (from 6.28.0). Does not imply
	 *  {@link #FEEDBACK_READ}. */
	FEEDBACK_WRITE("feedback:write", TokenAudience.BOTH),
	/** A tenant host's {@code GET /api/v1/legacy-script-history/**} (from 6.28.0). */
	SCRIPT_HISTORY_READ("script-history:read", TokenAudience.BOTH),
	/** A tenant host's {@code GET /api/v1/secrets/**}: list projects and secrets (never values), read grants, and
	 *  read a secret's value where the owner's grant allows it (from 6.59.0). Unlike the other tenant-host scopes it
	 *  is required even of an unconfined ({@link #MCP}) token. Off by default: a mint holds it only when asked. */
	SECRETS_READ("secrets:read", TokenAudience.BOTH),
	/** A tenant host's non-GET {@code /api/v1/secrets/**}: create and delete projects, set and delete secrets,
	 *  change grants (from 6.59.0). Does not imply {@link #SECRETS_READ}. Required even of an unconfined
	 *  ({@link #MCP}) token. Off by default. */
	SECRETS_WRITE("secrets:write", TokenAudience.BOTH);

	private final String wire;
	private final TokenAudience audience;

	TokenScope(String wire, TokenAudience audience) {
		this.wire = wire;
		this.audience = audience;
	}

	/** The stored and transmitted spelling, e.g. {@code kb:read}. */
	public String wire() {
		return wire;
	}

	/** Whose tokens may hold this scope (from 6.28.0). */
	public TokenAudience audience() {
		return audience;
	}

	/** The scope this spelling names, exactly (case-sensitive); empty for anything else. */
	public static Optional<TokenScope> fromWire(String value) {
		for (TokenScope scope : values()) {
			if (scope.wire.equals(value)) {
				return Optional.of(scope);
			}
		}
		return Optional.empty();
	}

	/**
	 * The scopes these spellings name, each by {@link #fromWire}; a spelling this release does not know is left out,
	 * so it grants nothing. Applies no legacy rule: it reads an EFFECTIVE set, as web-global sends one.
	 *
	 * @param values wire spellings, in any order, repeats allowed
	 * @return the known scopes among them; unmodifiable
	 */
	public static Set<TokenScope> knownOf(Collection<String> values) {
		EnumSet<TokenScope> known = EnumSet.noneOf(TokenScope.class);
		for (String value : values) {
			fromWire(value).ifPresent(known::add);
		}
		return Set.copyOf(known);
	}
}
