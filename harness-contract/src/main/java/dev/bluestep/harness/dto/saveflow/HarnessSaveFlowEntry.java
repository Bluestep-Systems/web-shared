package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * One entry of a save (web's {@code SaveFlowEntryView}): its number in the save and, when shown, its form, record
 * and entry ids. Ids are web's key text ({@code BaseKey.toString()}), opaque to the client.
 *
 * <p>The harness's reader is a BlueStep super user, who may view everything, so web sends every entry
 * {@code visible}. The flag is kept so the shape is the one web's own GraphQL and MCP serve, where a reader may be
 * shown an entry by number only.</p>
 *
 * @param seq      the entry's number in the save, from 1
 * @param visible  whether the entry is shown; false leaves every list below empty
 * @param formId   one element, the id of the form the entry is on; empty when hidden
 * @param formName at most one element, the form's name; empty when hidden or unreadable
 * @param recordId one element, the id of the record the entry is on; empty when hidden
 * @param entryId  at most one element, the entry's id; empty when hidden, or before a store gave it one
 */
public record HarnessSaveFlowEntry(
		@Positive int seq,
		boolean visible,
		@NotNull @Size(max = 1) List<@NotBlank String> formId,
		@NotNull @Size(max = 1) List<@NotNull String> formName,
		@NotNull @Size(max = 1) List<@NotBlank String> recordId,
		@NotNull @Size(max = 1) List<@NotBlank String> entryId) {

	/** Requires every component, and copies the lists so an entry cannot change once built. */
	public HarnessSaveFlowEntry {
		formId = List.copyOf(Objects.requireNonNull(formId, "formId"));
		formName = List.copyOf(Objects.requireNonNull(formName, "formName"));
		recordId = List.copyOf(Objects.requireNonNull(recordId, "recordId"));
		entryId = List.copyOf(Objects.requireNonNull(entryId, "entryId"));
	}

	/**
	 * A shown entry has its form and record; a hidden one has nothing but its number.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the ids agree with {@code visible}
	 */
	@JsonIgnore
	@AssertTrue(message = "a shown entry names its form and record; a hidden one names nothing")
	public boolean isIdsConsistentWithVisible() {
		return visible ? formId.size() == 1 && recordId.size() == 1
			: formId.isEmpty() && formName.isEmpty() && recordId.isEmpty() && entryId.isEmpty();
	}
}
