/**
 * The harness's save flow operations (1.4.0, CU-1k5g91bucbb, save-flow umbrella CU-1k5g91bu38p): web-global, for
 * BlueStep super users in Console, reading a tenant's save histories and reading and setting a unit's
 * {@code saveFlow} through the tenant's own web, under {@code /harness/save-flow/{tenantId}/}: list histories
 * ({@code POST histories}, {@link dev.bluestep.harness.dto.saveflow.HarnessSaveFlowListRequest} to
 * {@link dev.bluestep.harness.dto.saveflow.HarnessSaveFlowPage}), one history ({@code GET history?id=},
 * {@link dev.bluestep.harness.dto.saveflow.HarnessSaveFlowLookup}), a unit's settings ({@code GET settings?unit=},
 * {@link dev.bluestep.harness.dto.saveflow.HarnessSaveFlowSettings}) and setting them ({@code POST set-settings},
 * {@link dev.bluestep.harness.dto.saveflow.HarnessSetSaveFlowRequest} to
 * {@link dev.bluestep.harness.dto.saveflow.HarnessSetSaveFlowOutcome}).
 *
 * <p>The shapes mirror the views web's own GraphQL {@code saveFlows}/{@code saveFlow}/{@code effectiveSaveFlow} and
 * MCP {@code get_save_flows} serve ({@code myassn.relate.saveflow.read}): the same field names, the same event kinds
 * by the same {@code type} names. The harness's reader may view everything, so web serves it unredacted. No shape
 * holds personal data: a history keeps no field names and no values: an entry it wrote carries only the change-history version (1.6.0), where the change history holds the field-level changes.</p>
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}. Nothing on this wire is absent: a value that may be missing is a list of
 * at most one element, and a part that may be "not set here" is spelled out by a flag or an empty list.</p>
 */
@NullMarked
package dev.bluestep.harness.dto.saveflow;

import org.jspecify.annotations.NullMarked;
