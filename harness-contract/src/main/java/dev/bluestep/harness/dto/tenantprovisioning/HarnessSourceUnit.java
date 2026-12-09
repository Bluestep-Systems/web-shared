package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * One unit of a source tenant (1.3.0): a unit (classid 111000) under the source's association, as web's unit picker
 * lists it. A selective copy names units by {@link #seqnum}; choosing a parent takes its descendants, and a nested unit
 * may be chosen alone (it is reparented).
 *
 * @param seqnum       the unit's sequence number, positive
 * @param name         the unit's name
 * @param parentSeqnum at most one element: the unit's parent unit; empty for a top-level unit, or one whose parent is
 *                     not a unit
 */
public record HarnessSourceUnit(
		@Positive long seqnum,
		@NotNull String name,
		@NotNull @Size(max = 1) List<@NotNull @Positive Long> parentSeqnum) {

	/** Requires every component, and copies the list. */
	public HarnessSourceUnit {
		Objects.requireNonNull(name, "name");
		parentSeqnum = List.copyOf(parentSeqnum);
	}

	/**
	 * Whether the unit is not its own parent.
	 *
	 * @return whether it is not
	 */
	@JsonIgnore
	@AssertTrue(message = "a unit is not its own parent")
	public boolean isNotItsOwnParent() {
		return !parentSeqnum.contains(seqnum);
	}
}
