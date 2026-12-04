package dev.bluestep.global.dto.globaluserrecord;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;

/**
 * What decides which knowledge bases and registries one global user may reach through the gateway (6.4.0).
 * Facts, combined at the gateway with the token's scopes and the target (b6p gateway contract §Auth "Access");
 * {@code disabled} comes first in every check.
 *
 * @param user                 the account asked about
 * @param disabled             switched off by the monolith: nothing is reachable, whatever else is true
 * @param superUser            every tenant, every knowledge base
 * @param knowledgeBaseManager manages (registers, edits, pushes to) global knowledge bases. Today = superUser:
 *                             G3 is supers-only and no per-KB manager exists; a per-KB rule later is an
 *                             additive field. Push to a global KB = {@code knowledgeBaseManager}
 * @param vouchedTenantIds     tenants vouched for right now (global.tenant_user_access, unexpired), as
 *                             {@code U<seqnum>}, sorted; NOT widened for a super
 * @param historyManager       may rewrite knowledge-base history (force push, ref deletion): the account holds an
 *                             unrevoked history-manager grant, given by another super, AND is a super now. Losing
 *                             super turns it false without touching the grant. The gateway also requires the
 *                             token's {@code kb:rewrite} scope ({@code TokenScope.KB_REWRITE}); like every fact
 *                             here it is reported as it stands, so {@code disabled} still comes first
 * @param consoleAccess        (6.22.0, CU-1k5g91br5v7) the account's stored endorsements, decoded by web-global, hold
 *                             {@code CONSOLE_ACCESS}: the endorsement half of the gateway's temporary Console gate
 *                             (a fleet super AND this, while {@code gateway.console.require-endorsement} is on). A
 *                             fact, not a verdict: reported for any account, super or not. False when web-global holds
 *                             no key or the value does not decode (fail closed); absent from the wire of a web-global
 *                             before 6.22.0, which binds as false ({@link #fromWire}; ruling "bind absent as
 *                             false"), as the gateway's tree read takes it. Never the endorsements themselves
 */
public record GlobalUserAccessResponse(GlobalUserKey user, boolean disabled, boolean superUser,
		boolean knowledgeBaseManager, List<String> vouchedTenantIds, boolean historyManager, boolean consoleAccess) {

	public GlobalUserAccessResponse {
		vouchedTenantIds = List.copyOf(vouchedTenantIds);
	}

	/** The facts without {@code CONSOLE_ACCESS}, as a web-global before 6.22.0 answers them. */
	public GlobalUserAccessResponse(GlobalUserKey user, boolean disabled, boolean superUser,
			boolean knowledgeBaseManager, List<String> vouchedTenantIds, boolean historyManager) {
		this(user, disabled, superUser, knowledgeBaseManager, vouchedTenantIds, historyManager, false);
	}

	/**
	 * The wire's binding: every fact as sent, and {@code consoleAccess} absent or JSON null (a web-global before 6.22.0)
	 * as false, the gate's closed side, rather than a refusal to bind.
	 */
	@JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
	static GlobalUserAccessResponse fromWire(@JsonProperty("user") GlobalUserKey user,
			@JsonProperty("disabled") boolean disabled, @JsonProperty("superUser") boolean superUser,
			@JsonProperty("knowledgeBaseManager") boolean knowledgeBaseManager,
			@JsonProperty("vouchedTenantIds") List<String> vouchedTenantIds,
			@JsonProperty("historyManager") boolean historyManager,
			@JsonProperty("consoleAccess") @Nullable Boolean consoleAccess) {
		return new GlobalUserAccessResponse(user, disabled, superUser, knowledgeBaseManager, vouchedTenantIds,
				historyManager, Boolean.TRUE.equals(consoleAccess));
	}
}
