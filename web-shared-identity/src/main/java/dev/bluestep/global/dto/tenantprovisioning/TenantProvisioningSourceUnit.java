package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

/**
 * One unit of a source tenant (6.38.0), as the copy form's unit picker lists it.
 *
 * @param seqnum       the unit's sequence number; a selective copy names units by it
 * @param name         the unit's name
 * @param parentSeqnum its parent unit; absent for a top-level unit, or one whose parent is not a unit
 */
public record TenantProvisioningSourceUnit(long seqnum, String name, @Nullable Long parentSeqnum) {

	/** Requires the name. */
	public TenantProvisioningSourceUnit {
		Objects.requireNonNull(name, "name");
	}

	/** {@link #parentSeqnum}, as an {@code OptionalLong}. */
	public OptionalLong optParentSeqnum() {
		return parentSeqnum == null ? OptionalLong.empty() : OptionalLong.of(parentSeqnum);
	}
}
