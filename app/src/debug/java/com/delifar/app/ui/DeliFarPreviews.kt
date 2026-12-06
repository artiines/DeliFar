package com.delifar.app.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.delifar.app.cloud.BackendHealth
import com.delifar.app.cloud.CloudSyncStatus
import com.delifar.app.cloud.CloudSyncUiState
import com.delifar.app.data.EmployeeRole
import com.delifar.app.data.HoursMode
import com.delifar.app.data.InvoiceEntity
import com.delifar.app.data.InvoiceStatus
import com.delifar.app.data.InvoiceWithPages
import com.delifar.app.data.JobEntity
import com.delifar.app.data.JobListRow
import com.delifar.app.data.JobStatus
import com.delifar.app.data.JobType
import com.delifar.app.data.StoreEntity
import com.delifar.app.data.StoreHoursEntity
import com.delifar.app.data.StoreWithHours
import com.delifar.app.data.SyncState
import com.delifar.app.domain.BusinessRules
import com.delifar.app.ui.components.DeliFarSyncAlertStrip
import com.delifar.app.ui.components.DeliFarTopBarSyncPill
import com.delifar.app.ui.components.ProvideAppLocale
import com.delifar.app.ui.screens.HomeScreen
import com.delifar.app.ui.screens.ScheduleScreen
import com.delifar.app.ui.screens.StoresScreen
import com.delifar.app.ui.theme.DeliFarTheme

private object PreviewFixtures {
    val zone = BusinessRules.LA_ZONE
    val todayIso = BusinessRules.todayIso(zone)
    val yesterdayIso = BusinessRules.todayInZone(zone).minusDays(1).toString()

    val stores = listOf(
        StoreWithHours(
            store = StoreEntity(
                id = "st_1",
                name = "Glendale Fresh Market",
                address = "1100 S Brand Blvd, Glendale, CA 91204",
                lat = 34.1329,
                lon = -118.2551,
                providerId = null,
                phone = "(818) 555-0142",
                created = 1L,
                modified = 1L,
                locationConfirmed = true
            ),
            hours = listOf(
                StoreHoursEntity("st_1", 1, HoursMode.OPEN, "06:00-14:00"),
                StoreHoursEntity("st_1", 2, HoursMode.OPEN, "06:00-14:00"),
                StoreHoursEntity("st_1", 3, HoursMode.OPEN, "06:00-14:00"),
                StoreHoursEntity("st_1", 4, HoursMode.OPEN, "06:00-14:00"),
                StoreHoursEntity("st_1", 5, HoursMode.OPEN, "06:00-14:00"),
                StoreHoursEntity("st_1", 6, HoursMode.OPEN, "07:00-12:00"),
                StoreHoursEntity("st_1", 7, HoursMode.CLOSED, "")
            )
        ),
        StoreWithHours(
            store = StoreEntity(
                id = "st_2",
                name = "Burbank Deli & Provision",
                address = "240 N San Fernando Blvd, Burbank, CA 91502",
                lat = 34.1820,
                lon = -118.3090,
                providerId = null,
                phone = "(818) 555-0198",
                created = 1L,
                modified = 1L,
                locationConfirmed = false
            ),
            hours = listOf(
                StoreHoursEntity("st_2", 6, HoursMode.OPEN, "08:00-16:00")
            )
        )
    )

    val jobs = listOf(
        JobListRow(
            job = JobEntity(
                id = "job_1",
                storeId = "st_1",
                type = JobType.DELIVERY,
                date = todayIso,
                time = "08:30",
                status = JobStatus.PROGRESS,
                issue = null,
                snapshotName = "Glendale Fresh Market",
                snapshotAddress = "1100 S Brand Blvd, Glendale, CA 91204",
                snapshotLat = 34.1329,
                snapshotLon = -118.2551,
                created = 1L,
                modified = 1L,
                completed = null,
                reminderVersion = "v1",
                assignedDriverUid = "drv_1",
                assignedDriverName = "Armen K."
            ),
            lineCount = 6,
            invoiceCount = 1,
            signedInvoiceCount = 0,
            liveStoreName = "Glendale Fresh Market",
            liveStoreAddress = "1100 S Brand Blvd, Glendale, CA 91204",
            liveStoreLat = 34.1329,
            liveStoreLon = -118.2551,
            liveStorePhone = "(818) 555-0142"
        ),
        JobListRow(
            job = JobEntity(
                id = "job_2",
                storeId = "st_2",
                type = JobType.PICKUP,
                date = yesterdayIso,
                time = "14:00",
                status = JobStatus.PENDING,
                issue = null,
                snapshotName = "Burbank Deli & Provision",
                snapshotAddress = "240 N San Fernando Blvd, Burbank, CA 91502",
                snapshotLat = 34.1820,
                snapshotLon = -118.3090,
                created = 1L,
                modified = 1L,
                completed = null,
                reminderVersion = "v1"
            ),
            lineCount = 3,
            invoiceCount = 0,
            signedInvoiceCount = 0,
            liveStoreName = "Burbank Deli & Provision",
            liveStoreAddress = "240 N San Fernando Blvd, Burbank, CA 91502",
            liveStoreLat = 34.1820,
            liveStoreLon = -118.3090,
            liveStorePhone = "(818) 555-0198"
        )
    )

    val invoices = listOf(
        InvoiceWithPages(
            invoice = InvoiceEntity(
                id = "inv_1",
                companyId = "cmp_1",
                jobId = "job_1",
                storeId = "st_1",
                storeName = "Glendale Fresh Market",
                invoiceNumber = "INV-1042",
                status = InvoiceStatus.NOT_SIGNED,
                createdByUid = "drv_1",
                createdByName = "Armen K.",
                createdAt = System.currentTimeMillis() - 3600_000L,
                modifiedAt = System.currentTimeMillis(),
                signed = false
            ),
            pages = emptyList()
        ),
        InvoiceWithPages(
            invoice = InvoiceEntity(
                id = "inv_2",
                companyId = "cmp_1",
                jobId = "job_2",
                storeId = "st_2",
                storeName = "Burbank Deli & Provision",
                invoiceNumber = "INV-1041",
                status = InvoiceStatus.UPLOAD_FAILED,
                createdByUid = "drv_1",
                createdByName = "Armen K.",
                createdAt = System.currentTimeMillis() - 7200_000L,
                modifiedAt = System.currentTimeMillis(),
                signed = true,
                recipientName = "S. Petrosyan",
                syncState = SyncState.FAILED,
                uploadError = "Network timeout"
            ),
            pages = emptyList()
        )
    )
}

@Preview(name = "Home After Light", showBackground = true, widthDp = 360, heightDp = 780)
@Preview(name = "Home After Dark", showBackground = true, widthDp = 360, heightDp = 780, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenAfterPreview() {
    DeliFarTheme {
        ProvideAppLocale("en") {
            val syncState = CloudSyncUiState(firebaseConfigured = true, isAuthenticated = true, backendHealth = BackendHealth.REACHABLE)
            Column {
                DeliFarSyncAlertStrip(
                    status = CloudSyncStatus.UPLOAD_PENDING,
                    syncState = syncState,
                    pendingCount = 2,
                    failedCount = 0,
                    onTapSync = {},
                    onTapOpenAccount = {},
                    onOpenDetails = {}
                )
                HomeScreen(
                    stores = PreviewFixtures.stores,
                    jobRows = PreviewFixtures.jobs,
                    latestDraft = null,
                    zoneId = PreviewFixtures.zone,
                    userRole = EmployeeRole.OWNER,
                    companyName = "Glendale Logistics",
                    hasAccount = true,
                    onboardingDismissed = true,
                    invoices = PreviewFixtures.invoices,
                    topBarSyncAction = {
                        DeliFarTopBarSyncPill(
                            status = CloudSyncStatus.UPLOAD_PENDING,
                            pendingCount = 2,
                            failedCount = 0,
                            onClick = {}
                        )
                    },
                    onOpenSettings = {},
                    onOpenAccount = {},
                    onOpenTeam = {},
                    onNewJob = {},
                    onResumeDraft = {},
                    onDiscardDraft = {},
                    onOpenJob = {},
                    onAddStore = {},
                    onQuickStartJob = {},
                    onQuickCompleteJob = {},
                    onAddInvoiceForJob = { _, _ -> },
                    onDismissOnboarding = {},
                    onNotify = {}
                )
            }
        }
    }
}

@Preview(name = "Home Driver After", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun HomeDriverAfterPreview() {
    DeliFarTheme {
        ProvideAppLocale("en") {
            HomeScreen(
                stores = PreviewFixtures.stores,
                jobRows = PreviewFixtures.jobs.take(1),
                latestDraft = null,
                zoneId = PreviewFixtures.zone,
                userRole = EmployeeRole.DRIVER,
                companyName = "Glendale Logistics",
                hasAccount = true,
                onboardingDismissed = true,
                topBarSyncAction = {
                    DeliFarTopBarSyncPill(
                        status = CloudSyncStatus.FULLY_SYNCHRONIZED,
                        pendingCount = 0,
                        failedCount = 0,
                        onClick = {}
                    )
                },
                onOpenSettings = {},
                onOpenAccount = {},
                onOpenTeam = {},
                onNewJob = {},
                onResumeDraft = {},
                onDiscardDraft = {},
                onOpenJob = {},
                onAddStore = {},
                onQuickStartJob = {},
                onQuickCompleteJob = {},
                onAddInvoiceForJob = { _, _ -> },
                onDismissOnboarding = {},
                onNotify = {}
            )
        }
    }
}

@Preview(name = "Home Accountant After", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun HomeAccountantAfterPreview() {
    DeliFarTheme {
        ProvideAppLocale("en") {
            HomeScreen(
                stores = PreviewFixtures.stores,
                jobRows = PreviewFixtures.jobs,
                latestDraft = null,
                zoneId = PreviewFixtures.zone,
                userRole = EmployeeRole.ACCOUNTANT,
                companyName = "Glendale Logistics",
                hasAccount = true,
                onboardingDismissed = true,
                invoices = PreviewFixtures.invoices,
                topBarSyncAction = {
                    DeliFarTopBarSyncPill(
                        status = CloudSyncStatus.SYNCHRONIZATION_FAILED,
                        pendingCount = 0,
                        failedCount = 1,
                        onClick = {}
                    )
                },
                onOpenSettings = {},
                onOpenAccount = {},
                onOpenTeam = {},
                onNewJob = {},
                onResumeDraft = {},
                onDiscardDraft = {},
                onOpenJob = {},
                onAddStore = {},
                onQuickStartJob = {},
                onQuickCompleteJob = {},
                onAddInvoiceForJob = { _, _ -> },
                onDismissOnboarding = {},
                onNotify = {}
            )
        }
    }
}

@Preview(name = "Stores After", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun StoresScreenAfterPreview() {
    DeliFarTheme {
        ProvideAppLocale("en") {
            StoresScreen(
                stores = PreviewFixtures.stores,
                jobRows = PreviewFixtures.jobs,
                zoneId = PreviewFixtures.zone,
                canManage = true,
                topBarSyncAction = {
                    DeliFarTopBarSyncPill(
                        status = CloudSyncStatus.FULLY_SYNCHRONIZED,
                        pendingCount = 0,
                        failedCount = 0,
                        onClick = {}
                    )
                },
                onAddStore = {},
                onOpenStore = {}
            )
        }
    }
}

@Preview(name = "Schedule After", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun ScheduleScreenAfterPreview() {
    DeliFarTheme {
        ProvideAppLocale("en") {
            ScheduleScreen(
                stores = PreviewFixtures.stores,
                jobRows = PreviewFixtures.jobs,
                hasActiveStores = true,
                zoneId = PreviewFixtures.zone,
                userRole = EmployeeRole.OWNER,
                canManage = true,
                topBarSyncAction = {
                    DeliFarTopBarSyncPill(
                        status = CloudSyncStatus.OFFLINE_SAVING_LOCALLY,
                        pendingCount = 0,
                        failedCount = 0,
                        onClick = {}
                    )
                },
                onOpenJob = {},
                onNewJob = {},
                onQuickStartJob = {},
                onQuickCompleteJob = {}
            )
        }
    }
}
