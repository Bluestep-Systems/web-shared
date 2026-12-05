package dev.bluestep.global.dto.globaluserinvite;

/**
 * What the acting account may do with one invitation now, as web-global's invite policy answers it (6.30.0,
 * CU-1k5g91btxjk). The Console offers only the actions that are true.
 *
 * @param confirm turn its waiting account on
 * @param correct correct its bound address or phone
 * @param revoke  withdraw it
 */
public record GlobalUserInviteActions(boolean confirm, boolean correct, boolean revoke) {

	/** Nothing at all. */
	public static final GlobalUserInviteActions NONE = new GlobalUserInviteActions(false, false, false);
}
