package dev.bluestep.global.dto.endorsement;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The platform endorsements web's code knows (from 6.16.0): one constant per constant of the monolith's
 * {@code myassn.security.Endorsement} (from 6.60.0 web {@code e8ae2d0ade}, 30 ids), which a web test pins to this
 * list; and from 6.22.0 the ids web-shared adds that the monolith does not know ({@link #WEB_SHARED_ONLY}:
 * {@link #CONSOLE_ACCESS}).
 * The monolith stores and signs in with any token as free text ({@code User.delimitedStringToSet}, no enum parse), so
 * an id of web-shared's own survives its edit form and sign-in unchanged and opens no gate there.
 *
 * <p><b>The constant name is the stored id</b> ({@link #id()}), matched exactly and case-sensitively, as the monolith
 * matches it: {@code engineer} is not {@link #ENGINEER}.</p>
 *
 * <p><b>Catalog order is the declaration order, and it is stable</b>: grouped as {@link EndorsementGroup} orders the
 * groups, then as the Console lists each group. A reader that shows a held set shows it in this order; a later release
 * adds an id at the end of its group and never reorders.</p>
 *
 * <p><b>Implications are gates.</b> {@link #impliedBy()} names the endorsements that also open this one's gate in the
 * monolith ({@code EndorsementGate}: {@code CUSTOM_TECH} grants to ENGINEER, UBERTECH or TECH), and from 6.55.0 the
 * grant right for it. A reader may show an implied endorsement as held, since its holder passes the gate, with one
 * condition: <b>a grant right's implication holds only on a super user's account</b>, a true-super or a reseller super,
 * read from the account's record, so a reader shows the endorsement as held through a grant right only for a super
 * user. Each id is still stored, and granted, on its own.</p>
 *
 * <p><b>The {@code GRANT_} ids are grant rights</b> (from 6.43.0, {@link #optGrantRight}): each lets its holder, a global user, give one other
 * endorsement to someone else and take it away, and nothing else: on a tenant's users, and, for a true-super in the
 * Console, on global users. No grant right grants another, so a holder cannot pass theirs on. From 6.55.0 a grant
 * right also opens its endorsement's gate ({@link #impliedBy()}), only on a super user's account (a true-super or a
 * reseller super, read from the account's record): whoever may give an endorsement through a grant right may use it.
 * Its holder passes that gate whether or not the endorsement is stored, so a super user that held the right alone
 * keeps working and nothing stored changes. A tenant user, a global user who is not a super user, or a tenant user
 * elevated to run formulas as super gets nothing from a grant right. A grant right opens every gate its endorsement
 * opens: from 6.60.0 {@link #GRANT_ADVANCED_QUERY_RAW_TABLES} opens {@link #ADVANCED_QUERY}'s gate too, as
 * {@link #ADVANCED_QUERY_RAW_TABLES} does, though it grants ADVANCED_QUERY_RAW_TABLES alone.</p>
 *
 * <p>Labels and groups: U-PLAN §2.2 as Brendan approved it (2026-11-19); a marker with no drafted label is labelled
 * with its id. Descriptions follow the monolith's javadoc where it has one.</p>
 */
public enum PlatformEndorsement {

	ENGINEER("Engineer", EndorsementGroup.STAFF_TIER,
			"Top staff tier, above Uber tech. Also opens the Uber tech, Tech, Endpoints and Manage global users gates."),
	UBERTECH("Uber tech", EndorsementGroup.STAFF_TIER,
			"Staff tier above Tech. Also opens the Tech and Manage global users gates.", "ENGINEER"),
	TECH("Tech", EndorsementGroup.STAFF_TIER,
			"Staff tier. Also opens the Manage global users gate.", "ENGINEER", "UBERTECH"),

	ENDORSE("Grant endorsements", EndorsementGroup.ADMINISTRATION,
			"Able to add endorsements in Super > Global Users, and to read the surfaces that show them. Also opens the"
					+ " Manage global users gate."),
	GLOBALUSERS("Manage global users", EndorsementGroup.ADMINISTRATION,
			"Super > Global Users.", "ENGINEER", "UBERTECH", "TECH", "ENDORSE"),
	CLIENT_ENDORSE("Grant tenant users' endorsements", EndorsementGroup.ADMINISTRATION,
			"Setting a tenant user's platform endorsements field."),
	/**
	 * The temporary Console gate (6.22.0, CU-1k5g91br5v7): while the gateway's {@code gateway.console.require-endorsement}
	 * is on, a true-super reaches the Console only holding this. <b>web-shared's own id, not the monolith's</b>: web's
	 * {@code myassn.security.Endorsement} has no such constant, and keeps it as free text (it matches no gate there).
	 */
	CONSOLE_ACCESS("Console access", EndorsementGroup.ADMINISTRATION,
			"Temporary gate on the Console: a true-super reaches it only holding this, while the gateway requires it."),
	GRANT_ENDPOINT("Grant Endpoints", EndorsementGroup.ADMINISTRATION,
			"Adding the Endpoints endorsement to other users, or removing it, and no other endorsement. Covers tenant"
					+ " users, and global users in the Console. Honoured on global identities only. Also opens the"
					+ " Endpoints gate on a super user's account."),
	GRANT_GIT_GENERAL("Grant Tenant git repos", EndorsementGroup.ADMINISTRATION,
			"Adding the Tenant git repos endorsement to other users, or removing it, and no other endorsement. Covers"
					+ " tenant users, and global users in the Console. Honoured on global identities only. Also opens the"
					+ " Tenant git repos gate on a super user's account."),
	GRANT_KNOWLEDGE_BASE("Grant Tenant knowledge bases", EndorsementGroup.ADMINISTRATION,
			"Adding the Tenant knowledge bases endorsement to other users, or removing it, and no other endorsement."
					+ " Covers tenant users, and global users in the Console. Honoured on global identities only. Also"
					+ " opens the Tenant knowledge bases gate on a super user's account."),
	GRANT_ADVANCED_QUERY("Grant Advanced query", EndorsementGroup.ADMINISTRATION,
			"Adding the Advanced query endorsement to other users, or removing it, and no other endorsement. Covers"
					+ " tenant users, and global users in the Console. Honoured on global identities only. Also opens the"
					+ " Advanced query gate on a super user's account."),
	GRANT_ADVANCED_QUERY_RAW_TABLES("Grant Advanced query raw tables", EndorsementGroup.ADMINISTRATION,
			"Adding the Advanced query raw tables endorsement to other users, or removing it, and no other endorsement:"
					+ " not Advanced query alone. Covers tenant users, and global users in the Console. Honoured on global"
					+ " identities only. Also opens the Advanced query raw tables gate, and so the Advanced query gate, on a"
					+ " super user's account."),

	AITOOLS("AI tools", EndorsementGroup.CAPABILITIES,
			"The MCP transport, AI chat and the surfaces that advertise them. Honoured on global identities only."),
	AI_PRICING("AI pricing admin", EndorsementGroup.CAPABILITIES,
			"AI provider pricing admin (ai_unit_rate). Deliberately not carried by Engineer or Uber tech."),
	ORG_LOGS("Read org/script logs via AI (PHI)", EndorsementGroup.CAPABILITIES,
			"Reading on-disk organization and script logs through the AI tools. Logs can carry PHI: only for people"
					+ " whose AI client is covered for PHI."),
	LOG_VIEWER("Log viewer", EndorsementGroup.CAPABILITIES,
			"Tailing unit logs in the log viewer without being a true super."),
	FEEDBACK_TRIAGE("Feedback triage", EndorsementGroup.CAPABILITIES,
			"Triaging a tenant's feedback: an item's status, type and external reference, and answering its reporter."
					+ " Honoured on global identities only."),
	KNOWLEDGE_BASE("Tenant knowledge bases", EndorsementGroup.CAPABILITIES,
			"Managing a tenant's knowledge bases and pushing to their repos.", "GRANT_KNOWLEDGE_BASE"),
	GIT_GENERAL("Tenant git repos", EndorsementGroup.CAPABILITIES,
			"A tenant's general-purpose git repos (the /git/general proxy and git management), both directions.",
			"GRANT_GIT_GENERAL"),
	GIT_FULL("Git full", EndorsementGroup.CAPABILITIES,
			"Mounting a tenant's git repos from outside that tenant. Widens which organization, never which repos."),
	ENDPOINT("Endpoints", EndorsementGroup.CAPABILITIES, "The Endpoints gate.", "ENGINEER", "GRANT_ENDPOINT"),
	TABLE_PARTITIONING("Table partitioning", EndorsementGroup.CAPABILITIES,
			"Changing a form's partition configuration and running partition migrations."),
	FORMHISTORY("Edit form history", EndorsementGroup.CAPABILITIES, "Editing a Relate form's change history."),
	ONE_SITE_ENGINEER("Create One sites", EndorsementGroup.CAPABILITIES,
			"Creating a BlueStep One site. Standalone: Engineer does not imply it."),
	ALLOW_SCRIPT_INJECTION("Allow script injection", EndorsementGroup.CAPABILITIES,
			"Allows bypassing XSS protection to inject raw HTML content."),
	ADVANCED_QUERY("Advanced query", EndorsementGroup.CAPABILITIES,
			"The raw SQL clauses of a record query's advanced query options, for a reseller super user, over the forms of"
					+ " their own reseller's organizations and calling only allowlisted functions. A super user with no"
					+ " reseller needs none. Honoured on global identities only.",
			"ADVANCED_QUERY_RAW_TABLES", "GRANT_ADVANCED_QUERY", "GRANT_ADVANCED_QUERY_RAW_TABLES"),
	ADVANCED_QUERY_RAW_TABLES("Advanced query raw tables", EndorsementGroup.CAPABILITIES,
			"As Advanced query, and the clauses may also read the organization's own tables that are not forms. Also"
					+ " opens the Advanced query gate. Honoured on global identities only.",
			"GRANT_ADVANCED_QUERY_RAW_TABLES"),

	NOTBLUESTEPEMPLOYEE("Not a BlueStep employee", EndorsementGroup.MARKERS,
			"Marker, no gate: the person is not a BlueStep employee (read by a system field)."),
	BLUESTEP_CORP("BLUESTEP_CORP", EndorsementGroup.MARKERS, "Marker, no gate."),
	AL_TECH("AL_TECH", EndorsementGroup.MARKERS, "Marker, no gate."),
	COMMUNITYCC("COMMUNITYCC", EndorsementGroup.MARKERS, "Marker, no gate.");

	/**
	 * The ids web-shared catalogs that the monolith's {@code myassn.security.Endorsement} has no constant for (6.22.0):
	 * gates the gateway or web-global decide, never web. A pin of the catalog against web's enum leaves these out.
	 */
	public static final Set<PlatformEndorsement> WEB_SHARED_ONLY = Collections.unmodifiableSet(EnumSet.of(CONSOLE_ACCESS));

	/** Each endorsement that has a grant right, with that right. */
	private static final Map<PlatformEndorsement, PlatformEndorsement> GRANT_RIGHTS = Map.of(
			ENDPOINT, GRANT_ENDPOINT,
			GIT_GENERAL, GRANT_GIT_GENERAL,
			KNOWLEDGE_BASE, GRANT_KNOWLEDGE_BASE,
			ADVANCED_QUERY, GRANT_ADVANCED_QUERY,
			ADVANCED_QUERY_RAW_TABLES, GRANT_ADVANCED_QUERY_RAW_TABLES);

	private static final Map<String, PlatformEndorsement> BY_ID = Stream.of(values())
			.collect(Collectors.toUnmodifiableMap(PlatformEndorsement::id, Function.identity()));

	private final String label;
	private final EndorsementGroup group;
	private final String description;
	private final List<String> impliedByIds;

	PlatformEndorsement(String label, EndorsementGroup group, String description, String... impliedBy) {
		this.label = label;
		this.group = group;
		this.description = description;
		this.impliedByIds = List.of(impliedBy);
	}

	/** The id as the account's {@code attribs} stores it, and as the monolith matches it: the constant's name. */
	public String id() {
		return name();
	}

	/** What the Console calls it. */
	public String label() {
		return label;
	}

	/** Which group the Console shows it in. */
	public EndorsementGroup group() {
		return group;
	}

	/** One or two sentences on what it opens. */
	public String description() {
		return description;
	}

	/**
	 * The endorsements that also open this one's gate, in catalog order: from 6.55.0 its grant right ({@link
	 * #optGrantRight()}) among them, which opens it only on a super user's account (a true-super or a reseller super,
	 * read from the account's record); a reader shows this one as held through a grant right only for a super user.
	 * Each is stored on its own; holding one does not store this one.
	 */
	public List<PlatformEndorsement> impliedBy() {
		return impliedByIds.stream().map(PlatformEndorsement::valueOf).sorted().toList();
	}

	/**
	 * The grant right for this endorsement (6.43.1): the one whose holder may give this endorsement to someone else and
	 * take it away, without holding {@link #ENDORSE}. Empty for an endorsement only ENDORSE may grant, which every grant
	 * right is. From 6.55.0 the right is also in this endorsement's {@link #impliedBy()}, an implication that holds only
	 * on a super user's account (a true-super or a reseller super, by the record).
	 */
	public Optional<PlatformEndorsement> optGrantRight() {
		return Optional.ofNullable(GRANT_RIGHTS.get(this));
	}

	/** The endorsement this stored id is, matched exactly; empty for a token no constant claims. */
	public static Optional<PlatformEndorsement> fromId(String id) {
		return Optional.ofNullable(BY_ID.get(id));
	}

	/**
	 * Every endorsement, in catalog order, {@link #WEB_SHARED_ONLY} ones included. For the Console's side: web-global's
	 * codec and endorsement write (which keep and grant CONSOLE_ACCESS), and the gateway's {@code endorsementCatalog},
	 * where a true-super grants it.
	 */
	public static List<PlatformEndorsement> catalog() {
		return List.of(values());
	}

	/**
	 * The endorsements the monolith's {@code myassn.security.Endorsement} knows, in catalog order: {@link #catalog()}
	 * less {@link #WEB_SHARED_ONLY}. For web's side: web's test that pins its enum to this catalog must move to this
	 * list when web takes 6.22.0 (against {@link #catalog()} it would now fail on CONSOLE_ACCESS), and any monolith or
	 * tenant-user form that offers endorsements must offer only these. CONSOLE_ACCESS is granted from the Console alone.
	 */
	public static List<PlatformEndorsement> monolithCatalog() {
		return Stream.of(values()).filter(endorsement -> !WEB_SHARED_ONLY.contains(endorsement)).toList();
	}
}
