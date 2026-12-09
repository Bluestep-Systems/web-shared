package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.AssertTrue;

/**
 * Who a tenant is (1.3.0): its organization's name, description and contacts, and its reseller. The source operation
 * answers the source's, so a copy's form starts from it; a submit carries the new tenant's, for all three kinds (a
 * selective copy honours every field, where web's old path kept only the name). Each cap is web's column width
 * ({@code global.association.name}, {@code global.organization}'s columns), counted in code points as the database
 * counts them ({@link #isWithinColumnWidths()}), so a stored value always fits.
 *
 * <p>The source's answer may hold empty strings (web stores what the tenant has); a submit's must be complete
 * ({@link #isComplete()}). {@link #toString()} never prints the contact details or the organization email.</p>
 *
 * @param name              the organization's name, at most {@value #MAX_NAME} characters
 * @param description       its description, at most {@value #MAX_DESCRIPTION}; empty when there is none
 * @param organizationEmail the organization's support email, at most {@value #MAX_EMAIL}
 * @param contactName       the contact person, at most {@value #MAX_CONTACT_NAME}
 * @param contactAddress    the contact's postal address, at most {@value #MAX_CONTACT_ADDRESS}
 * @param contactPhone      the contact's phone, at most {@value #MAX_CONTACT_PHONE}, as web's phone rule takes it
 * @param contactEmail      the contact's email, at most {@value #MAX_EMAIL}
 * @param reseller          the reseller the tenant belongs to
 */
public record HarnessTenantProfile(
		@NotNull String name,
		@NotNull String description,
		@NotNull String organizationEmail,
		@NotNull String contactName,
		@NotNull String contactAddress,
		@NotNull String contactPhone,
		@NotNull String contactEmail,
		@NotNull @Valid HarnessResellerKey reseller) {

	/** {@code global.association.name}. */
	public static final int MAX_NAME = 100;

	/** {@code global.organization.description}. */
	public static final int MAX_DESCRIPTION = 4000;

	/** {@code global.organization.supportemail} and {@code contactemail}. */
	public static final int MAX_EMAIL = 50;

	/** {@code global.organization.contactname}. */
	public static final int MAX_CONTACT_NAME = 100;

	/** {@code global.organization.contactaddress}. */
	public static final int MAX_CONTACT_ADDRESS = 255;

	/** {@code global.organization.contactphone}. */
	public static final int MAX_CONTACT_PHONE = 20;

	/** Requires every component. */
	public HarnessTenantProfile {
		Objects.requireNonNull(name, "name");
		Objects.requireNonNull(description, "description");
		Objects.requireNonNull(organizationEmail, "organizationEmail");
		Objects.requireNonNull(contactName, "contactName");
		Objects.requireNonNull(contactAddress, "contactAddress");
		Objects.requireNonNull(contactPhone, "contactPhone");
		Objects.requireNonNull(contactEmail, "contactEmail");
		Objects.requireNonNull(reseller, "reseller");
	}

	/**
	 * Whether every member a new tenant needs is filled: all but the description. A submit's profile must be.
	 *
	 * <p>{@code @JsonIgnore}: an {@code isX} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it is complete
	 */
	@JsonIgnore
	public boolean isComplete() {
		return !name.isBlank() && !organizationEmail.isBlank() && !contactName.isBlank() && !contactAddress.isBlank()
			&& !contactPhone.isBlank() && !contactEmail.isBlank();
	}

	/**
	 * Whether every member fits its column, counted in code points: a name of 100 characters, one of them outside the
	 * Basic Multilingual Plane, fits, though it is 101 UTF-16 units.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether every member fits
	 */
	@JsonIgnore
	@AssertTrue(message = "every profile member fits its column")
	public boolean isWithinColumnWidths() {
		return fits(name, MAX_NAME) && fits(description, MAX_DESCRIPTION) && fits(organizationEmail, MAX_EMAIL)
			&& fits(contactName, MAX_CONTACT_NAME) && fits(contactAddress, MAX_CONTACT_ADDRESS)
			&& fits(contactPhone, MAX_CONTACT_PHONE) && fits(contactEmail, MAX_EMAIL);
	}

	private static boolean fits(String value, int max) {
		return value.codePointCount(0, value.length()) <= max;
	}

	/** The name, description and reseller; the emails and the contact's details redacted. */
	@Override
	public String toString() {
		return "HarnessTenantProfile[name=" + name + ", description=" + description
			+ ", organizationEmail=<redacted>, contactName=<redacted>, contactAddress=<redacted>"
			+ ", contactPhone=<redacted>, contactEmail=<redacted>, reseller=" + reseller + "]";
	}
}
