package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;

import dev.bluestep.global.dto.constraints.CodePointSize;
import dev.bluestep.global.dto.tenantaccess.ResellerKey;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Who a tenant is (6.38.0): its organization's name, description and contacts, and its reseller. A source answers its
 * own ({@link TenantProvisioningSource#profile()}) so a copy's form starts from it; a request carries the new tenant's,
 * which must be complete (all but the description). The caps are web's column widths, in code points as the database counts them. {@link #toString()} never prints
 * the emails or the contact's details.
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
public record TenantProvisioningProfile(
		@NotNull @CodePointSize(max = MAX_NAME) String name,
		@NotNull @CodePointSize(max = MAX_DESCRIPTION) String description,
		@NotNull @CodePointSize(max = MAX_EMAIL) String organizationEmail,
		@NotNull @CodePointSize(max = MAX_CONTACT_NAME) String contactName,
		@NotNull @CodePointSize(max = MAX_CONTACT_ADDRESS) String contactAddress,
		@NotNull @CodePointSize(max = MAX_CONTACT_PHONE) String contactPhone,
		@NotNull @CodePointSize(max = MAX_EMAIL) String contactEmail,
		@NotNull @Valid ResellerKey reseller) {

	/** web's {@code global.association.name}. */
	public static final int MAX_NAME = 100;

	/** web's {@code global.organization.description}. */
	public static final int MAX_DESCRIPTION = 4000;

	/** web's {@code global.organization.supportemail} and {@code contactemail}. */
	public static final int MAX_EMAIL = 50;

	/** web's {@code global.organization.contactname}. */
	public static final int MAX_CONTACT_NAME = 100;

	/** web's {@code global.organization.contactaddress}. */
	public static final int MAX_CONTACT_ADDRESS = 255;

	/** web's {@code global.organization.contactphone}. */
	public static final int MAX_CONTACT_PHONE = 20;

	/** Requires every member. */
	public TenantProvisioningProfile {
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
	 * Whether every member a new tenant needs is filled: all but the description.
	 *
	 * @return whether it is complete
	 */
	public boolean complete() {
		return !name.isBlank() && !organizationEmail.isBlank() && !contactName.isBlank() && !contactAddress.isBlank()
				&& !contactPhone.isBlank() && !contactEmail.isBlank();
	}

	/** The name, description and reseller; the emails and the contact's details redacted. */
	@Override
	public String toString() {
		return "TenantProvisioningProfile[name=" + name + ", description=" + description
				+ ", organizationEmail=<redacted>, contactName=<redacted>, contactAddress=<redacted>"
				+ ", contactPhone=<redacted>, contactEmail=<redacted>, reseller=" + reseller + "]";
	}
}
