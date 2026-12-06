package com.delifar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.delifar.app.R
import com.delifar.app.cloud.CloudSyncStatus
import com.delifar.app.cloud.CloudSyncUiState
import com.delifar.app.domain.BusinessRules
import com.delifar.app.ui.theme.DeliFarRadius
import com.delifar.app.ui.theme.DeliFarSpacing
import com.delifar.app.ui.theme.DeliFarThemeTokens
import com.delifar.app.ui.theme.tabular
import java.time.ZoneId

enum class DeliFarCardTone {
    DEFAULT,
    SUBTLE,
    SPOTLIGHT,
    WARNING,
    DANGER
}

/**
 * Layer 3: Standardized Card primitive on a 4dp grid with single border declaration.
 */
@Composable
fun DeliFarCard(
    modifier: Modifier = Modifier,
    tone: DeliFarCardTone = DeliFarCardTone.DEFAULT,
    contentPadding: PaddingValues = PaddingValues(DeliFarSpacing.lg),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val sem = DeliFarThemeTokens.colors
    val containerColor = when (tone) {
        DeliFarCardTone.DEFAULT -> MaterialTheme.colorScheme.surface
        DeliFarCardTone.SUBTLE -> sem.surfaceSubtle
        DeliFarCardTone.SPOTLIGHT -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (sem.isDark) 0.35f else 0.42f)
        DeliFarCardTone.WARNING -> sem.warningContainer
        DeliFarCardTone.DANGER -> MaterialTheme.colorScheme.surface
    }
    val border = when (tone) {
        DeliFarCardTone.DEFAULT -> BorderStroke(1.dp, sem.hairline)
        DeliFarCardTone.SUBTLE -> BorderStroke(1.dp, sem.hairline)
        DeliFarCardTone.SPOTLIGHT -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        DeliFarCardTone.WARNING -> BorderStroke(1.dp, sem.warning.copy(alpha = 0.55f))
        DeliFarCardTone.DANGER -> BorderStroke(1.25.dp, sem.danger.copy(alpha = 0.65f))
    }

    val clickableModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    Card(
        modifier = clickableModifier,
        shape = RoundedCornerShape(DeliFarRadius.card),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm),
            content = content
        )
    }
}

/**
 * Compact, non-wrapping status pill with semantic colors (light & dark mode safe).
 */
@Composable
fun DeliFarStatusPill(
    text: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(DeliFarRadius.badge))
            .background(bg)
            .padding(horizontal = DeliFarSpacing.sm, vertical = DeliFarSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.xs)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * KPI Metric tile with tabular-nums, balanced hierarchy, and light/dark semantic contrast.
 */
@Composable
fun DeliFarStatTile(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.Transparent,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ),
        shape = RoundedCornerShape(DeliFarRadius.card),
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null
    ) {
        Column(
            modifier = Modifier.padding(horizontal = DeliFarSpacing.md, vertical = DeliFarSpacing.md),
            verticalArrangement = Arrangement.spacedBy(DeliFarSpacing.xxs)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.tabular(),
                color = contentColor,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean section header with optional tabular count badge and trailing action.
 */
@Composable
fun DeliFarSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    accentColor: Color = MaterialTheme.colorScheme.onBackground,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val sem = DeliFarThemeTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = DeliFarSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (count != null) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(DeliFarRadius.badge))
                        .background(sem.surfaceSubtle)
                        .padding(horizontal = DeliFarSpacing.sm, vertical = DeliFarSpacing.xxs)
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
            ) {
                Text(actionLabel)
            }
        }
    }
}

/**
 * Consistent empty, offline, or error state block with single primary action.
 */
@Composable
fun DeliFarEmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val sem = DeliFarThemeTokens.colors
    DeliFarCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = DeliFarSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(sem.surfaceSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(DeliFarSpacing.xs))
                Button(
                    onClick = onAction,
                    modifier = Modifier.defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

/**
 * Shared search input with consistent shape, 48dp minimum height, and clear button.
 */
@Composable
fun DeliFarSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = lStr(R.string.clear))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(DeliFarRadius.card),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
    )
}

@Composable
fun syncPillShortLabel(
    status: CloudSyncStatus,
    pendingCount: Int = 0,
    failedCount: Int = 0
): String = when (status) {
    CloudSyncStatus.OFFLINE_SAVING_LOCALLY -> lStr(R.string.sync_pill_offline)
    CloudSyncStatus.CONFIGURED_NOT_SIGNED_IN,
    CloudSyncStatus.AUTHENTICATION_REQUIRED -> lStr(R.string.sync_pill_auth)
    CloudSyncStatus.CONNECTING -> lStr(R.string.sync_pill_connecting)
    CloudSyncStatus.SYNCHRONIZING -> lStr(R.string.sync_pill_syncing)
    CloudSyncStatus.FULLY_SYNCHRONIZED -> lStr(R.string.sync_pill_synced)
    CloudSyncStatus.UPLOAD_PENDING -> lStr(R.string.sync_pill_pending, pendingCount.coerceAtLeast(1))
    CloudSyncStatus.SYNCHRONIZATION_FAILED -> lStr(R.string.sync_pill_failed, failedCount.coerceAtLeast(1))
    CloudSyncStatus.ACCESS_DENIED_OR_UNCONFIGURED -> lStr(R.string.sync_pill_denied)
}

/**
 * Compact TopAppBar synchronization indicator replacing the persistent full-width banner.
 * Maintains clear visibility for pending uploads, offline state, and sync failures with 48dp target.
 */
@Composable
fun DeliFarTopBarSyncPill(
    status: CloudSyncStatus,
    pendingCount: Int,
    failedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = syncStatusColors(status)
    val icon = when (status) {
        CloudSyncStatus.OFFLINE_SAVING_LOCALLY -> Icons.Default.CloudOff
        CloudSyncStatus.CONFIGURED_NOT_SIGNED_IN,
        CloudSyncStatus.AUTHENTICATION_REQUIRED -> Icons.Default.Lock
        CloudSyncStatus.CONNECTING,
        CloudSyncStatus.SYNCHRONIZING -> Icons.Default.CloudSync
        CloudSyncStatus.FULLY_SYNCHRONIZED -> Icons.Default.CloudDone
        CloudSyncStatus.UPLOAD_PENDING -> Icons.Default.CloudUpload
        CloudSyncStatus.SYNCHRONIZATION_FAILED,
        CloudSyncStatus.ACCESS_DENIED_OR_UNCONFIGURED -> Icons.Default.ErrorOutline
    }
    val label = syncPillShortLabel(status, pendingCount, failedCount)

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = DeliFarSpacing.touchTarget, minHeight = DeliFarSpacing.touchTarget)
            .clip(RoundedCornerShape(DeliFarRadius.pill))
            .clickable(onClick = onClick)
            .padding(horizontal = DeliFarSpacing.xs, vertical = DeliFarSpacing.xs),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(DeliFarRadius.pill),
            color = bg,
            border = BorderStroke(1.dp, fg.copy(alpha = 0.28f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = syncStatusLabel(status, pendingCount, failedCount),
                    tint = fg,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = fg,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Slim high-visibility alert strip shown only for critical sync failures, access errors,
 * or pending uploads requiring authentication.
 */
@Composable
fun DeliFarSyncAlertStrip(
    status: CloudSyncStatus,
    syncState: CloudSyncUiState,
    pendingCount: Int,
    failedCount: Int,
    onTapSync: () -> Unit,
    onTapOpenAccount: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCritical = status == CloudSyncStatus.SYNCHRONIZATION_FAILED ||
        status == CloudSyncStatus.ACCESS_DENIED_OR_UNCONFIGURED ||
        status == CloudSyncStatus.AUTHENTICATION_REQUIRED ||
        (status == CloudSyncStatus.UPLOAD_PENDING && pendingCount > 0)
    if (!isCritical) return

    val (bg, fg) = syncStatusColors(status)
    val needsAuth = status == CloudSyncStatus.AUTHENTICATION_REQUIRED
    val icon = when (status) {
        CloudSyncStatus.AUTHENTICATION_REQUIRED -> Icons.Default.Lock
        CloudSyncStatus.UPLOAD_PENDING -> Icons.Default.CloudUpload
        else -> Icons.Default.ErrorOutline
    }

    Surface(
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                .padding(horizontal = DeliFarSpacing.lg, vertical = DeliFarSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm),
                modifier = Modifier.weight(1f)
            ) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = syncStatusLabel(status, pendingCount, failedCount),
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = fg,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!syncState.lastError.isNullOrBlank() &&
                        (status == CloudSyncStatus.SYNCHRONIZATION_FAILED || status == CloudSyncStatus.ACCESS_DENIED_OR_UNCONFIGURED)
                    ) {
                        Text(
                            text = syncState.lastError,
                            style = MaterialTheme.typography.labelSmall,
                            color = fg.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.width(DeliFarSpacing.sm))
            TextButton(
                onClick = if (needsAuth) onTapOpenAccount else onTapSync,
                modifier = Modifier.defaultMinSize(minHeight = DeliFarSpacing.touchTarget),
                contentPadding = PaddingValues(horizontal = DeliFarSpacing.sm)
            ) {
                Text(
                    text = if (needsAuth) lStr(R.string.sign_in) else lStr(R.string.sync_now),
                    style = MaterialTheme.typography.labelMedium,
                    color = fg,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Interactive ModalBottomSheet revealing full sync diagnostics, queue state, and recovery actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncDiagnosticsSheet(
    status: CloudSyncStatus,
    syncState: CloudSyncUiState,
    pendingCount: Int,
    failedCount: Int,
    companyName: String?,
    lastSyncedAt: Long?,
    zoneId: ZoneId,
    onDismiss: () -> Unit,
    onTapSync: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val (bg, fg) = syncStatusColors(status)
    val effectiveLastSync = syncState.lastSyncedAt ?: lastSyncedAt
    val sem = DeliFarThemeTokens.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = DeliFarRadius.sheet, topEnd = DeliFarRadius.sheet),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DeliFarSpacing.xl, vertical = DeliFarSpacing.sm)
                .padding(bottom = DeliFarSpacing.xxl),
            verticalArrangement = Arrangement.spacedBy(DeliFarSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lStr(R.string.sync_status_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (!companyName.isNullOrBlank()) {
                        Text(
                            text = companyName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                DeliFarStatusPill(
                    text = syncPillShortLabel(status, pendingCount, failedCount),
                    bg = bg,
                    fg = fg
                )
            }

            HorizontalDivider(color = sem.hairline)

            Text(
                text = when (status) {
                    CloudSyncStatus.CONFIGURED_NOT_SIGNED_IN,
                    CloudSyncStatus.AUTHENTICATION_REQUIRED -> lStr(R.string.sync_sheet_auth_desc)
                    CloudSyncStatus.OFFLINE_SAVING_LOCALLY -> lStr(R.string.sync_sheet_offline_desc)
                    else -> syncStatusLabel(status, pendingCount, failedCount)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.md)
            ) {
                DeliFarStatTile(
                    label = lStr(R.string.sync_queue_counts, pendingCount, failedCount).substringBefore("•").trim(),
                    value = pendingCount.toString(),
                    containerColor = sem.surfaceSubtle,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                DeliFarStatTile(
                    label = lStr(R.string.metric_upload_failed),
                    value = failedCount.toString(),
                    containerColor = if (failedCount > 0) sem.dangerContainer else sem.surfaceSubtle,
                    contentColor = if (failedCount > 0) sem.onDangerContainer else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = if (effectiveLastSync != null) {
                    lStr(R.string.sync_last_synced, BusinessRules.formatTimestamp(effectiveLastSync, zoneId))
                } else {
                    lStr(R.string.sync_never_synced)
                },
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!syncState.lastError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(DeliFarRadius.control),
                    color = sem.dangerContainer,
                    border = BorderStroke(1.dp, sem.danger.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = syncState.lastError,
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.onDangerContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DeliFarSpacing.md)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)
            ) {
                if (status == CloudSyncStatus.CONFIGURED_NOT_SIGNED_IN ||
                    status == CloudSyncStatus.AUTHENTICATION_REQUIRED
                ) {
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenAccount()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                    ) {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(lStr(R.string.sign_in))
                    }
                } else {
                    Button(
                        onClick = {
                            onTapSync()
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(lStr(R.string.sync_now))
                    }
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenSettings()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(lStr(R.string.open_settings), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
