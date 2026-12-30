package dev.bluestep.global.dto.tenantrequest;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * A ready-made tenant a new one can start from (6.64.0).
 *
 * @param id             the template's id, {@code assisted-living}
 * @param name           its name
 * @param summary        one line on it
 * @param availability   whether it can be asked for
 * @param tags           its main areas, a few words each
 * @param audience       who it is for; absent on a template that is not ready
 * @param dayOne         what a customer can do on day one
 * @param areas          what is inside
 * @param pictures       its pictures, paths on the site
 * @param sourceTenantId the tenant a new one is copied from, {@code U<number>}; for true supers only
 */
public record TenantTemplateView(String id, String name, String summary, TenantTemplateAvailability availability,
		List<String> tags, @Nullable String audience, List<Action> dayOne, List<Area> areas, List<Picture> pictures,
		@Nullable String sourceTenantId) {

	/** Requires every non-optional member, and copies the lists; an omitted list is empty. */
	public TenantTemplateView {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(name, "name");
		Objects.requireNonNull(summary, "summary");
		availability = availability == null ? TenantTemplateAvailability.UNKNOWN : availability;
		tags = tags == null ? List.of() : List.copyOf(tags);
		dayOne = dayOne == null ? List.of() : List.copyOf(dayOne);
		areas = areas == null ? List.of() : List.copyOf(areas);
		pictures = pictures == null ? List.of() : List.copyOf(pictures);
	}

	/** {@link #audience}, as an {@code Optional}. */
	public Optional<String> optAudience() {
		return Optional.ofNullable(audience);
	}

	/** {@link #sourceTenantId}, as an {@code Optional}. */
	public Optional<String> optSourceTenantId() {
		return Optional.ofNullable(sourceTenantId);
	}

	/**
	 * Something a customer can do on day one.
	 *
	 * @param title      what it is
	 * @param pictureUrl its picture, a path on the site, when there is one
	 */
	public record Action(String title, @Nullable String pictureUrl) {

		/** Requires the title. */
		public Action {
			Objects.requireNonNull(title, "title");
		}

		/** {@link #pictureUrl}, as an {@code Optional}. */
		public Optional<String> optPictureUrl() {
			return Optional.ofNullable(pictureUrl);
		}
	}

	/**
	 * An area inside the template.
	 *
	 * @param name        its name
	 * @param description one line on it
	 */
	public record Area(String name, String description) {

		/** Requires both. */
		public Area {
			Objects.requireNonNull(name, "name");
			Objects.requireNonNull(description, "description");
		}
	}

	/**
	 * A picture of the template.
	 *
	 * @param url     a path on the site
	 * @param caption what it shows
	 */
	public record Picture(String url, String caption) {

		/** Requires both. */
		public Picture {
			Objects.requireNonNull(url, "url");
			Objects.requireNonNull(caption, "caption");
		}
	}
}
