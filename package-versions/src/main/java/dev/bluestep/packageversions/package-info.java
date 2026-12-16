/**
 * Package versions as the marketplace and the schema apply read them: {@link dev.bluestep.packageversions.SemVer}
 * (semver.org ordering, {@code v}-prefixed tags) and {@link dev.bluestep.packageversions.VersionReq} (Cargo's
 * requirement syntax). One implementation, so web's apply and web-global's gateway resolve a range the same way.
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}. NullAway runs with {@code OnlyNullMarked}, so this annotation is what
 * opts the package into analysis.</p>
 */
@NullMarked
package dev.bluestep.packageversions;

import org.jspecify.annotations.NullMarked;
