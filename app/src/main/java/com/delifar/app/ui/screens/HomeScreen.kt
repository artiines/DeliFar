package com.delifar.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.delifar.app.R
import com.delifar.app.cloud.FirebaseServices
import com.delifar.app.data.DraftEntity
import com.delifar.app.data.EmployeeRole
import com.delifar.app.data.InvoiceStatus
import com.delifar.app.data.InvoiceWithPages
import com.delifar.app.data.JobItemEntity
import com.delifar.app.data.JobListRow
import com.delifar.app.data.JobStatus
import com.delifar.app.data.StoreWithHours
import com.delifar.app.data.SyncState
import com.delifar.app.domain.BusinessRules
import com.delifar.app.domain.RolePermissions
import com.delifar.app.ui.components.DeliFarCard
import com.delifar.app.ui.components.DeliFarCardTone
import com.delifar.app.ui.components.DeliFarEmptyState
import com.delifar.app.ui.components.DeliFarSectionHeader
import com.delifar.app.ui.components.DeliFarStatTile
import com.delifar.app.ui.components.DeliFarStatusPill
import com.delifar.app.ui.components.JobCard
import com.delifar.app.ui.components.LocalAppLocale
import com.delifar.app.ui.components.ReceivingWindowStatusTag
import com.delifar.app.ui.components.ReportIssueDialog
import com.delifar.app.ui.components.invoiceStatusColors
import com.delifar.app.ui.components.invoiceStatusLabel
import com.delifar.app.ui.components.jobTypeLabel
import com.delifar.app.ui.components.lStr
import com.delifar.app.ui.components.launchDialer
import com.delifar.app.ui.components.launchDirections
import com.delifar.app.ui.components.roleLabel
import com.delifar.app.ui.components.statusColors
import com.delifar.app.ui.components.statusLabel
import com.delifar.app.ui.components.todayHoursSummary
import com.delifar.app.ui.theme.DeliFarRadius
import com.delifar.app.ui.theme.DeliFarSpacing
import com.delifar.app.ui.theme.DeliFarThemeTokens
import com.delifar.app.ui.theme.tabular
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private data class DriverWorkloadRow(
    val driverName: String,
    val activeCount: Int,
    val doneTodayCount: Int
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    stores: List<StoreWithHours>,
    jobRows: List<JobListRow>,
    latestDraft: DraftEntity?,
    zoneId: ZoneId,
    userRole: String,
    companyName: String?,
    hasAccount: Boolean,
    onboardingDismissed: Boolean,
    offlineCompaniesToClaimCount: Int = 0,
    invoices: List<InvoiceWithPages> = emptyList(),
    topBarSyncAction: @Composable () -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenTeam: () -> Unit,
    onOpenSchedule: () -> Unit = {},
    onOpenInvoices: () -> Unit = {},
    onNewJob: () -> Unit,
    onResumeDraft: (DraftEntity) -> Unit,
    onDiscardDraft: (String) -> Unit,
    onOpenJob: (String) -> Unit,
    onAddStore: () -> Unit,
    onQuickStartJob: (String) -> Unit,
    onQuickCompleteJob: (String) -> Unit,
    onAddInvoiceForJob: (String, String) -> Unit,
    onLoadJobItems: suspend (String) -> List<JobItemEntity> = { emptyList() },
    onReportIssue: (jobId: String, issueType: String, note: String, keepOpen: Boolean, actuals: Map<String, String>, onDone: () -> Unit) -> Unit = { _, _, _, _, _, onDone -> onDone() },
    onDismissOnboarding: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val appLocale = LocalAppLocale.current
    val sem = DeliFarThemeTokens.colors
    val today = remember(zoneId) { BusinessRules.todayInZone(zoneId) }
    val todayIso = today.toString()
    val prettyDate = remember(today, appLocale) {
        today.format(DateTimeFormatter.ofPattern("EEE, MMM d", appLocale))
    }

    val storesById = remember(stores) { stores.associateBy { it.store.id } }
    val activeStores = remember(stores) { stores.filter { !it.store.archived } }
    val overdueJobs = remember(jobRows, today) {
        BusinessRules.sortJobsForDay(jobRows.filter { BusinessRules.isOverdue(it.job.date, it.job.status, today) })
    }
    val todayJobs = remember(jobRows, todayIso) {
        BusinessRules.sortJobsForDay(jobRows.filter { it.job.date == todayIso })
    }
    val activeTodayJobs = remember(todayJobs) { todayJobs.filter { it.job.status in JobStatus.ACTIVE } }
    val completedTodayCount = remember(todayJobs) { todayJobs.count { it.job.status == JobStatus.COMPLETED } }
    val unassignedActiveCount = remember(jobRows) {
        jobRows.count { it.job.status in JobStatus.ACTIVE && it.job.assignedDriverUid.isNullOrBlank() }
    }
    val driverWorkloads = remember(todayJobs, overdueJobs) {
        val relevant = (todayJobs + overdueJobs).distinctBy { it.job.id }
        relevant
            .filter { it.job.assignedDriverName.isNotBlank() }
            .groupBy { it.job.assignedDriverName }
            .map { (name, rows) ->
                DriverWorkloadRow(
                    driverName = name,
                    activeCount = rows.count { it.job.status in JobStatus.ACTIVE },
                    doneTodayCount = rows.count { it.job.date == todayIso && it.job.status == JobStatus.COMPLETED }
                )
            }
            .sortedByDescending { it.activeCount }
    }

    val nextStop: JobListRow? = remember(activeTodayJobs, overdueJobs) {
        activeTodayJobs.firstOrNull { it.job.status == JobStatus.PROGRESS }
            ?: activeTodayJobs.firstOrNull()
            ?: overdueJobs.firstOrNull()
    }

    var quickIssueTarget by remember { mutableStateOf<JobListRow?>(null) }
    val quickIssueItems by produceState<List<JobItemEntity>>(initialValue = emptyList(), key1 = quickIssueTarget?.job?.id) {
        val targetId = quickIssueTarget?.job?.id
        value = if (targetId != null) onLoadJobItems(targetId) else emptyList()
    }

    val todayActiveCount = activeTodayJobs.size
    val canManage = RolePermissions.canManageStoresAndJobs(userRole)
    val canUpdateJobs = RolePermissions.canUpdateAssignedJobs(userRole)
    val canUploadInvoices = RolePermissions.canUploadAndSignInvoices(userRole)
    val isAccountant = userRole == EmployeeRole.ACCOUNTANT
    val invalidCoordMsg = lStr(R.string.invalid_store_coordinates)

    val setupComplete = if (canManage) {
        activeStores.isNotEmpty() && jobRows.isNotEmpty()
    } else {
        !companyName.isNullOrBlank() || jobRows.isNotEmpty() || invoices.isNotEmpty()
    }
    val showSetupChecklist = !onboardingDismissed && !setupComplete

    fun navigateToRow(row: JobListRow) {
        val store = storesById[row.job.storeId]?.store
        val lat = store?.lat ?: row.job.snapshotLat
        val lon = store?.lon ?: row.job.snapshotLon
        val launched = launchDirections(context, lat, lon, row.displayStoreName, row.displayStoreAddress)
        if (!launched) onNotify(invalidCoordMsg)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = companyName?.ifBlank { lStr(R.string.home_title) } ?: lStr(R.string.home_title),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$prettyDate • ${roleLabel(userRole)}",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    topBarSyncAction()
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.defaultMinSize(
                            minWidth = DeliFarSpacing.touchTarget,
                            minHeight = DeliFarSpacing.touchTarget
                        )
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = lStr(R.string.settings))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (activeStores.isNotEmpty() && canManage) {
                ExtendedFloatingActionButton(
                    onClick = onNewJob,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(lStr(R.string.new_job)) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = DeliFarSpacing.lg, end = DeliFarSpacing.lg, top = DeliFarSpacing.sm, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(DeliFarSpacing.md)
        ) {
            // Explicit Offline-to-Cloud Company Claiming Prompt on Home when signed in
            if (offlineCompaniesToClaimCount > 0) {
                item {
                    DeliFarCard(
                        tone = DeliFarCardTone.WARNING,
                        contentPadding = PaddingValues(DeliFarSpacing.md),
                        onClick = onOpenAccount
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = lStr(R.string.claim_offline_home_banner, offlineCompaniesToClaimCount),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = sem.onWarningContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(DeliFarSpacing.sm))
                            Button(
                                onClick = onOpenAccount,
                                modifier = Modifier.defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                            ) {
                                Text(lStr(R.string.claim_offline_company_action))
                            }
                        }
                    }
                }
            }

            // Guided First-Time Setup Checklist
            if (showSetupChecklist) {
                item {
                    QuickSetupCard(
                        hasAccount = hasAccount || !FirebaseServices.isConfigured,
                        hasCompany = !companyName.isNullOrBlank(),
                        hasStore = activeStores.isNotEmpty(),
                        hasDelivery = jobRows.isNotEmpty(),
                        canManage = canManage,
                        onOpenAccount = onOpenAccount,
                        onAddStore = onAddStore,
                        onNewJob = onNewJob,
                        onDismiss = onDismissOnboarding
                    )
                }
            }

            // Unsaved Job Draft Recovery Banner
            if (latestDraft != null && canManage) {
                item {
                    DeliFarCard(
                        tone = DeliFarCardTone.WARNING,
                        contentPadding = PaddingValues(DeliFarSpacing.md)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = sem.onWarningContainer,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(DeliFarSpacing.md))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lStr(R.string.draft_banner_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = sem.onWarningContainer
                                )
                                Text(
                                    text = latestDraft.date.ifBlank { todayIso },
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = sem.onWarningContainer.copy(alpha = 0.85f)
                                )
                            }
                            TextButton(
                                onClick = { onDiscardDraft(latestDraft.jobId) },
                                modifier = Modifier.defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                            ) {
                                Text(lStr(R.string.draft_discard), color = sem.danger)
                            }
                            Button(
                                onClick = { onResumeDraft(latestDraft) },
                                modifier = Modifier.defaultMinSize(minHeight = DeliFarSpacing.touchTarget),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(lStr(R.string.draft_resume))
                            }
                        }
                    }
                }
            }

            if (isAccountant) {
                // ACCOUNTANT DASHBOARD: Paperwork, Invoice Status & Reporting (no dispatch/driver clutter)
                val activeInvoices = invoices.filter { it.invoice.status != InvoiceStatus.VOIDED }
                val unsignedCount = activeInvoices.count { !it.invoice.signed }
                val failedCount = activeInvoices.count {
                    it.invoice.status == InvoiceStatus.UPLOAD_FAILED || it.invoice.syncState == SyncState.FAILED
                }
                val verifiedCount = activeInvoices.count {
                    it.invoice.signed && it.invoice.status == InvoiceStatus.SYNCHRONIZED
                }
                val attentionInvoices = activeInvoices.filter {
                    !it.invoice.signed ||
                        it.invoice.status == InvoiceStatus.UPLOAD_FAILED ||
                        it.invoice.syncState == SyncState.FAILED ||
                        it.invoice.status == InvoiceStatus.PENDING_UPLOAD
                }.take(6)

                item {
                    DeliFarSectionHeader(title = lStr(R.string.accountant_overview_title))
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)
                        ) {
                            DeliFarStatTile(
                                label = lStr(R.string.metric_unsigned),
                                value = unsignedCount.toString(),
                                containerColor = if (unsignedCount > 0) sem.warningContainer else sem.surfaceSubtle,
                                contentColor = if (unsignedCount > 0) sem.onWarningContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            DeliFarStatTile(
                                label = lStr(R.string.metric_upload_failed),
                                value = failedCount.toString(),
                                containerColor = if (failedCount > 0) sem.dangerContainer else sem.surfaceSubtle,
                                contentColor = if (failedCount > 0) sem.onDangerContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            DeliFarStatTile(
                                label = lStr(R.string.metric_signed_synced),
                                value = verifiedCount.toString(),
                                containerColor = sem.successContainer,
                                contentColor = sem.onSuccessContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = onOpenInvoices,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(DeliFarSpacing.sm))
                            Text(lStr(R.string.open_invoices_action))
                        }
                    }
                }

                item {
                    DeliFarSectionHeader(
                        title = lStr(R.string.accountant_attention_title),
                        count = attentionInvoices.size
                    )
                }

                if (attentionInvoices.isEmpty()) {
                    item {
                        DeliFarEmptyState(
                            icon = Icons.Default.Verified,
                            title = lStr(R.string.accountant_overview_title),
                            body = lStr(R.string.accountant_all_clear),
                            actionLabel = lStr(R.string.open_invoices_action),
                            onAction = onOpenInvoices
                        )
                    }
                } else {
                    items(attentionInvoices, key = { "acct_inv_${it.invoice.id}" }) { iwp ->
                        val inv = iwp.invoice
                        val (bg, fg) = invoiceStatusColors(inv.status)
                        DeliFarCard(onClick = onOpenInvoices) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${inv.invoiceNumber} (v${inv.version})",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(DeliFarSpacing.sm))
                                DeliFarStatusPill(
                                    text = invoiceStatusLabel(inv.status),
                                    bg = bg,
                                    fg = fg
                                )
                            }
                            Text(
                                text = inv.storeName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${BusinessRules.formatTimestamp(inv.createdAt, zoneId)} • ${inv.createdByName}",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // OWNER / MANAGER (Dispatch Overview) OR DRIVER (Assigned Route & Next Stop)
                if (canManage) {
                    item {
                        DeliFarSectionHeader(title = lStr(R.string.dispatch_overview_title))
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)) {
                        if (canManage) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)
                            ) {
                                DeliFarStatTile(
                                    label = lStr(R.string.today),
                                    value = todayActiveCount.toString(),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                DeliFarStatTile(
                                    label = lStr(R.string.overdue),
                                    value = overdueJobs.size.toString(),
                                    containerColor = if (overdueJobs.isNotEmpty()) sem.dangerContainer else sem.surfaceSubtle,
                                    contentColor = if (overdueJobs.isNotEmpty()) sem.onDangerContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)
                            ) {
                                DeliFarStatTile(
                                    label = lStr(R.string.metric_unassigned),
                                    value = unassignedActiveCount.toString(),
                                    containerColor = if (unassignedActiveCount > 0) sem.warningContainer else sem.surfaceSubtle,
                                    contentColor = if (unassignedActiveCount > 0) sem.onWarningContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                DeliFarStatTile(
                                    label = lStr(R.string.home_completed_today),
                                    value = completedTodayCount.toString(),
                                    containerColor = sem.successContainer,
                                    contentColor = sem.onSuccessContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)
                            ) {
                                DeliFarStatTile(
                                    label = lStr(R.string.today),
                                    value = todayActiveCount.toString(),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                DeliFarStatTile(
                                    label = lStr(R.string.overdue),
                                    value = overdueJobs.size.toString(),
                                    containerColor = if (overdueJobs.isNotEmpty()) sem.dangerContainer else sem.surfaceSubtle,
                                    contentColor = if (overdueJobs.isNotEmpty()) sem.onDangerContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                DeliFarStatTile(
                                    label = lStr(R.string.home_completed_today),
                                    value = completedTodayCount.toString(),
                                    containerColor = sem.successContainer,
                                    contentColor = sem.onSuccessContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (todayJobs.isNotEmpty()) {
                            val progress = (completedTodayCount.toFloat() / todayJobs.size.toFloat()).coerceIn(0f, 1f)
                            DeliFarCard(contentPadding = PaddingValues(horizontal = DeliFarSpacing.md, vertical = DeliFarSpacing.sm)) {
                                Text(
                                    text = lStr(R.string.shift_progress_label, completedTodayCount, todayJobs.size),
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(DeliFarRadius.pill))
                                )
                            }
                        }
                    }
                }

                // Manager / Owner Unassigned Alert + Driver Workload + Quick Management Actions
                if (canManage) {
                    if (unassignedActiveCount > 0) {
                        item {
                            DeliFarCard(
                                tone = DeliFarCardTone.WARNING,
                                contentPadding = PaddingValues(horizontal = DeliFarSpacing.md, vertical = DeliFarSpacing.sm),
                                onClick = onOpenSchedule
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = sem.onWarningContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = lStr(R.string.unassigned_jobs_alert, unassignedActiveCount),
                                            style = MaterialTheme.typography.labelLarge.tabular(),
                                            color = sem.onWarningContainer
                                        )
                                    }
                                    Text(
                                        text = lStr(R.string.assign_action),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = sem.onWarningContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (driverWorkloads.isNotEmpty()) {
                        item {
                            DeliFarCard {
                                Text(
                                    text = lStr(R.string.driver_workload_title),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                driverWorkloads.take(4).forEachIndexed { idx, dw ->
                                    if (idx > 0) HorizontalDivider(color = sem.hairline)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                Icons.Default.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = dw.driverName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = lStr(R.string.driver_stops_summary, dw.activeCount, dw.doneTodayCount),
                                            style = MaterialTheme.typography.labelMedium.tabular(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)
                        ) {
                            OutlinedButton(
                                onClick = onOpenTeam,
                                modifier = Modifier.defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                            ) {
                                Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(lStr(R.string.team_management))
                            }
                            OutlinedButton(
                                onClick = onAddStore,
                                modifier = Modifier.defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                            ) {
                                Icon(Icons.Default.Store, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(lStr(R.string.add_store))
                            }
                        }
                    }
                }

                // Priority Spotlight: Next Scheduled Stop with One-Tap Actions
                if (nextStop != null) {
                    item {
                        val stopStore = storesById[nextStop.job.storeId]
                        val hoursText = stopStore?.let { todayHoursSummary(it.hours, zoneId) }
                        val phone = stopStore?.store?.phone.orEmpty()
                        val isOverdue = BusinessRules.isOverdue(nextStop.job.date, nextStop.job.status, today)
                        NextStopSpotlightCard(
                            row = nextStop,
                            receivingHoursToday = hoursText,
                            storeHours = stopStore?.hours.orEmpty(),
                            zoneId = zoneId,
                            isOverdue = isOverdue,
                            canUpdateStatus = canUpdateJobs,
                            canUploadInvoice = canUploadInvoices,
                            hasPhone = phone.isNotBlank(),
                            onOpenJob = { onOpenJob(nextStop.job.id) },
                            onNavigate = { navigateToRow(nextStop) },
                            onCall = { launchDialer(context, phone) },
                            onAdvanceStatus = {
                                if (nextStop.job.status == JobStatus.PROGRESS) {
                                    onQuickCompleteJob(nextStop.job.id)
                                } else {
                                    onQuickStartJob(nextStop.job.id)
                                }
                            },
                            onInvoice = { onAddInvoiceForJob(nextStop.job.id, nextStop.job.storeId) },
                            onQuickIssue = { quickIssueTarget = nextStop }
                        )
                    }
                }

                // Empty store prompt (if onboarding dismissed)
                if (activeStores.isEmpty() && canManage && onboardingDismissed) {
                    item {
                        DeliFarEmptyState(
                            icon = Icons.Default.Store,
                            title = lStr(R.string.stores_title),
                            body = lStr(R.string.home_add_first_store),
                            actionLabel = lStr(R.string.add_store),
                            onAction = onAddStore
                        )
                    }
                }

                // Overdue jobs
                if (overdueJobs.isNotEmpty()) {
                    item {
                        DeliFarSectionHeader(
                            title = lStr(R.string.home_overdue_jobs),
                            count = overdueJobs.size,
                            accentColor = sem.danger
                        )
                    }
                    items(overdueJobs, key = { "overdue_${it.job.id}" }) { row ->
                        val storeWithHours = storesById[row.job.storeId]
                        val phone = storeWithHours?.store?.phone.orEmpty()
                        JobCard(
                            row = row,
                            zoneId = zoneId,
                            onClick = { onOpenJob(row.job.id) },
                            receivingHoursToday = storeWithHours?.let { todayHoursSummary(it.hours, zoneId) },
                            storeHours = storeWithHours?.hours.orEmpty(),
                            onQuickNavigate = { navigateToRow(row) },
                            onQuickCall = if (phone.isNotBlank()) ({ launchDialer(context, phone) }) else null,
                            onQuickAdvanceStatus = if (canUpdateJobs) {
                                {
                                    if (row.job.status == JobStatus.PROGRESS) onQuickCompleteJob(row.job.id)
                                    else onQuickStartJob(row.job.id)
                                }
                            } else null,
                            onQuickInvoice = if (canUploadInvoices) {
                                { onAddInvoiceForJob(row.job.id, row.job.storeId) }
                            } else null
                        )
                    }
                }

                // Today's jobs
                item {
                    DeliFarSectionHeader(
                        title = lStr(R.string.home_today_jobs),
                        count = todayJobs.size
                    )
                }

                if (todayJobs.isEmpty()) {
                    item {
                        DeliFarEmptyState(
                            icon = Icons.Default.LocalShipping,
                            title = lStr(R.string.home_today_jobs),
                            body = lStr(R.string.home_no_work_today),
                            actionLabel = if (activeStores.isNotEmpty() && canManage) lStr(R.string.new_job) else null,
                            onAction = if (activeStores.isNotEmpty() && canManage) onNewJob else null
                        )
                    }
                } else {
                    items(todayJobs, key = { "today_${it.job.id}" }) { row ->
                        val storeWithHours = storesById[row.job.storeId]
                        val phone = storeWithHours?.store?.phone.orEmpty()
                        JobCard(
                            row = row,
                            zoneId = zoneId,
                            onClick = { onOpenJob(row.job.id) },
                            receivingHoursToday = storeWithHours?.let { todayHoursSummary(it.hours, zoneId) },
                            storeHours = storeWithHours?.hours.orEmpty(),
                            onQuickNavigate = { navigateToRow(row) },
                            onQuickCall = if (phone.isNotBlank()) ({ launchDialer(context, phone) }) else null,
                            onQuickAdvanceStatus = if (canUpdateJobs) {
                                {
                                    if (row.job.status == JobStatus.PROGRESS) onQuickCompleteJob(row.job.id)
                                    else onQuickStartJob(row.job.id)
                                }
                            } else null,
                            onQuickInvoice = if (canUploadInvoices) {
                                { onAddInvoiceForJob(row.job.id, row.job.storeId) }
                            } else null
                        )
                    }
                }
            }
        }

        quickIssueTarget?.let { target ->
            ReportIssueDialog(
                items = quickIssueItems,
                initialIssue = target.job.issue,
                initialNote = target.job.issueNote,
                onDismiss = { quickIssueTarget = null },
                onSubmit = { issueType, note, keepOpen, actuals ->
                    onReportIssue(target.job.id, issueType, note, keepOpen, actuals) {
                        quickIssueTarget = null
                    }
                }
            )
        }
    }
}

@Composable
private fun QuickSetupCard(
    hasAccount: Boolean,
    hasCompany: Boolean,
    hasStore: Boolean,
    hasDelivery: Boolean,
    canManage: Boolean,
    onOpenAccount: () -> Unit,
    onAddStore: () -> Unit,
    onNewJob: () -> Unit,
    onDismiss: () -> Unit
) {
    DeliFarCard(tone = DeliFarCardTone.DEFAULT) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lStr(R.string.setup_checklist_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = lStr(R.string.setup_checklist_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
            ) {
                Text(lStr(R.string.setup_dismiss))
            }
        }

        SetupChecklistRow(
            title = lStr(R.string.setup_step_account),
            done = hasAccount,
            onClick = onOpenAccount
        )
        if (canManage) {
            SetupChecklistRow(
                title = lStr(R.string.setup_step_company),
                done = hasCompany,
                onClick = onOpenAccount
            )
            SetupChecklistRow(
                title = lStr(R.string.setup_step_store),
                done = hasStore,
                onClick = onAddStore
            )
            SetupChecklistRow(
                title = lStr(R.string.setup_step_delivery),
                done = hasDelivery,
                enabled = hasStore,
                onClick = onNewJob
            )
        } else {
            SetupChecklistRow(
                title = lStr(R.string.setup_step_join_team),
                done = hasCompany,
                onClick = onOpenAccount
            )
        }
    }
}

@Composable
private fun SetupChecklistRow(
    title: String,
    done: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val sem = DeliFarThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = DeliFarSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.md)
    ) {
        Icon(
            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = when {
                done -> sem.success
                enabled -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            },
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (done) FontWeight.Normal else FontWeight.Medium
        )
    }
}

@Composable
private fun NextStopSpotlightCard(
    row: JobListRow,
    receivingHoursToday: String?,
    storeHours: List<com.delifar.app.data.StoreHoursEntity>,
    zoneId: ZoneId,
    isOverdue: Boolean,
    canUpdateStatus: Boolean,
    canUploadInvoice: Boolean,
    hasPhone: Boolean,
    onOpenJob: () -> Unit,
    onNavigate: () -> Unit,
    onCall: () -> Unit,
    onAdvanceStatus: () -> Unit,
    onInvoice: () -> Unit,
    onQuickIssue: () -> Unit
) {
    val sem = DeliFarThemeTokens.colors
    val (badgeBg, badgeFg) = statusColors(row.job.status, isOverdue)
    val isInProgress = row.job.status == JobStatus.PROGRESS

    DeliFarCard(
        tone = if (isOverdue) DeliFarCardTone.DANGER else DeliFarCardTone.SPOTLIGHT,
        onClick = onOpenJob
    ) {
        // Header row: Title gets weight(1f) so the status pill never clips on narrow phones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lStr(R.string.next_stop_title),
                style = MaterialTheme.typography.labelLarge,
                color = if (isOverdue) sem.danger else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(DeliFarSpacing.sm))
            DeliFarStatusPill(
                text = if (isOverdue) lStr(R.string.overdue) else statusLabel(row.job.status),
                bg = badgeBg,
                fg = badgeFg
            )
        }

        Text(
            text = row.displayStoreName,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = row.displayStoreAddress,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = "${jobTypeLabel(row.job.type)} • ${row.job.date} • ${row.job.time ?: lStr(R.string.untimed)}",
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!receivingHoursToday.isNullOrBlank() || storeHours.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = receivingHoursToday.orEmpty(),
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (storeHours.isNotEmpty()) {
                    Spacer(Modifier.width(DeliFarSpacing.sm))
                    ReceivingWindowStatusTag(hours = storeHours, zoneId = zoneId)
                }
            }
        }

        // Primary one-handed thumb actions row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)
        ) {
            Button(
                onClick = onNavigate,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
            ) {
                Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(lStr(R.string.directions), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (canUpdateStatus) {
                Button(
                    onClick = onAdvanceStatus,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isInProgress) sem.success else MaterialTheme.colorScheme.secondary,
                        contentColor = if (isInProgress) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = DeliFarSpacing.touchTarget)
                ) {
                    Icon(
                        imageVector = if (isInProgress) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isInProgress) lStr(R.string.action_complete) else lStr(R.string.action_start),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Secondary one-handed driver actions row (Call, Invoice/Sign, 1-tap Issue)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DeliFarSpacing.sm)
        ) {
            if (hasPhone) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = DeliFarSpacing.touchTarget),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(lStr(R.string.call_store), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (canUploadInvoice) {
                OutlinedButton(
                    onClick = onInvoice,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = DeliFarSpacing.touchTarget),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(lStr(R.string.quick_invoice_action), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            OutlinedButton(
                onClick = onQuickIssue,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = DeliFarSpacing.touchTarget),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = sem.warning, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(lStr(R.string.quick_issue_action), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
