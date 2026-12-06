package com.delifar.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h780dp-xhdpi")
class DeliFarDesignAndDashboardUiTests {

    @get:Rule
    val composeRule = createComposeRule()

    private val zone = BusinessRules.LA_ZONE
    private val todayIso = BusinessRules.todayIso(zone)

    private val sampleStores = listOf(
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
            hours = listOf(StoreHoursEntity("st_1", 1, HoursMode.OPEN, "07:00-14:00"))
        )
    )

    private val sampleJobs = listOf(
        JobListRow(
            job = JobEntity(
                id = "job_1",
                storeId = "st_1",
                type = JobType.DELIVERY,
                date = todayIso,
                time = "09:00",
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
                assignedDriverUid = null,
                assignedDriverName = ""
            ),
            lineCount = 4,
            invoiceCount = 1,
            signedInvoiceCount = 0,
            liveStoreName = "Glendale Fresh Market",
            liveStoreAddress = "1100 S Brand Blvd, Glendale, CA 91204",
            liveStoreLat = 34.1329,
            liveStoreLon = -118.2551,
            liveStorePhone = "(818) 555-0142"
        )
    )

    private val sampleInvoices = listOf(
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
                createdAt = 1_700_000_000_000L,
                modifiedAt = 1_700_000_000_000L,
                signed = false
            ),
            pages = emptyList()
        ),
        InvoiceWithPages(
            invoice = InvoiceEntity(
                id = "inv_2",
                companyId = "cmp_1",
                jobId = "job_1",
                storeId = "st_1",
                storeName = "Glendale Fresh Market",
                invoiceNumber = "INV-1043",
                status = InvoiceStatus.UPLOAD_FAILED,
                createdByUid = "drv_1",
                createdByName = "Armen K.",
                createdAt = 1_700_000_100_000L,
                modifiedAt = 1_700_000_100_000L,
                signed = true,
                syncState = SyncState.FAILED,
                uploadError = "Timeout"
            ),
            pages = emptyList()
        )
    )

    @Test
    fun ownerDashboard_showsDispatchOverviewAndUnassignedAlert() {
        composeRule.setContent {
            DeliFarTheme {
                ProvideAppLocale("en") {
                    HomeScreen(
                        stores = sampleStores,
                        jobRows = sampleJobs,
                        latestDraft = null,
                        zoneId = zone,
                        userRole = EmployeeRole.OWNER,
                        companyName = "Glendale Logistics",
                        hasAccount = true,
                        onboardingDismissed = true,
                        invoices = sampleInvoices,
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

        composeRule.onNodeWithText("Dispatch Overview").assertIsDisplayed()
        composeRule.onNodeWithText("Unassigned").assertIsDisplayed()
        composeRule.onNodeWithText("Team & Company").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Settings").assertIsDisplayed()
    }

    @Test
    fun driverDashboard_showsNextStopWithoutManagerDispatchControls() {
        composeRule.setContent {
            DeliFarTheme {
                ProvideAppLocale("en") {
                    HomeScreen(
                        stores = sampleStores,
                        jobRows = sampleJobs,
                        latestDraft = null,
                        zoneId = zone,
                        userRole = EmployeeRole.DRIVER,
                        companyName = "Glendale Logistics",
                        hasAccount = true,
                        onboardingDismissed = true,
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

        composeRule.onNodeWithText("Next Scheduled Stop").assertIsDisplayed()
        composeRule.onNodeWithText("Dispatch Overview").assertDoesNotExist()
        composeRule.onNodeWithText("Team & Company").assertDoesNotExist()
    }

    @Test
    fun accountantDashboard_showsInvoicesOverviewWithoutDriverSpotlight() {
        composeRule.setContent {
            DeliFarTheme {
                ProvideAppLocale("en") {
                    HomeScreen(
                        stores = sampleStores,
                        jobRows = sampleJobs,
                        latestDraft = null,
                        zoneId = zone,
                        userRole = EmployeeRole.ACCOUNTANT,
                        companyName = "Glendale Logistics",
                        hasAccount = true,
                        onboardingDismissed = true,
                        invoices = sampleInvoices,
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

        composeRule.onNodeWithText("Paperwork & Invoices").assertIsDisplayed()
        composeRule.onNodeWithText("Review Invoices").assertIsDisplayed()
        composeRule.onNodeWithText("#INV-1042 (v1)").assertIsDisplayed()
        composeRule.onNodeWithText("Next Scheduled Stop").assertDoesNotExist()
        composeRule.onNodeWithText("Dispatch Overview").assertDoesNotExist()
    }

    @Test
    fun syncPillAndAlertStrip_surfaceFailuresAndPendingUploadsAndRespondToTap() {
        var pillClicked = false
        var retryClicked = false
        composeRule.setContent {
            DeliFarTheme(darkTheme = true) {
                ProvideAppLocale("en") {
                    androidx.compose.foundation.layout.Column {
                        DeliFarTopBarSyncPill(
                            status = CloudSyncStatus.SYNCHRONIZATION_FAILED,
                            pendingCount = 1,
                            failedCount = 2,
                            onClick = { pillClicked = true }
                        )
                        DeliFarSyncAlertStrip(
                            status = CloudSyncStatus.SYNCHRONIZATION_FAILED,
                            syncState = CloudSyncUiState(
                                firebaseConfigured = true,
                                isAuthenticated = true,
                                backendHealth = BackendHealth.REACHABLE,
                                lastError = "Permission denied"
                            ),
                            pendingCount = 1,
                            failedCount = 2,
                            onTapSync = { retryClicked = true },
                            onTapOpenAccount = {},
                            onOpenDetails = {}
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("2 failed").performClick()
        assertTrue(pillClicked)
        composeRule.onNodeWithText("Retry Sync").performClick()
        assertTrue(retryClicked)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun compact320dp_scheduleAndStores_renderLocalizedRussianWithoutCrash() {
        composeRule.setContent {
            DeliFarTheme(darkTheme = true) {
                ProvideAppLocale("ru") {
                    androidx.compose.foundation.layout.Column {
                        StoresScreen(
                            stores = sampleStores,
                            jobRows = sampleJobs,
                            zoneId = zone,
                            canManage = true,
                            onAddStore = {},
                            onOpenStore = {}
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("Магазины").assertIsDisplayed()
        composeRule.onNodeWithText("Glendale Fresh Market").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun compact320dp_scheduleWeekStrip_usesLocalizedWeekArrows() {
        composeRule.setContent {
            DeliFarTheme {
                ProvideAppLocale("hy") {
                    ScheduleScreen(
                        stores = sampleStores,
                        jobRows = sampleJobs,
                        hasActiveStores = true,
                        zoneId = zone,
                        userRole = EmployeeRole.OWNER,
                        canManage = true,
                        onOpenJob = {},
                        onNewJob = {}
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("Նախորդ շաբաթ").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Հաջորդ շաբաթ").assertIsDisplayed()
    }
}
