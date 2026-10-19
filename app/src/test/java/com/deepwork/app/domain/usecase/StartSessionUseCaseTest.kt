package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.Settings
import com.deepwork.app.domain.testdouble.FakeBlockingController
import com.deepwork.app.domain.testdouble.FakeClock
import com.deepwork.app.domain.testdouble.FakeHealthEventRepository
import com.deepwork.app.domain.testdouble.FakeNotificationController
import com.deepwork.app.domain.testdouble.FakePermissionChecker
import com.deepwork.app.domain.testdouble.FakeProtectionServiceController
import com.deepwork.app.domain.testdouble.FakeSessionRepository
import com.deepwork.app.domain.testdouble.FakeSettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StartSessionUseCaseTest {
    @Test
    fun savesSessionBeforeStartingRequestedProtection() =
        runBlocking {
            val sessionRepository = FakeSessionRepository()
            val blockingController = FakeBlockingController()
            val notificationController = FakeNotificationController()
            val protectionServiceController = FakeProtectionServiceController()
            val useCase =
                StartSessionUseCase(
                    sessionRepository = sessionRepository,
                    healthEventRepository = FakeHealthEventRepository(),
                    blockingController = blockingController,
                    notificationController = notificationController,
                    preconditionEvaluator = preconditionEvaluator(),
                    protectionServiceController = protectionServiceController,
                    clock = FakeClock(),
                )
            blockingController.onStartProtecting = { owner ->
                assertNotNull(sessionRepository.storedSession(owner.id))
            }

            val result =
                useCase(
                    StartSessionCommand(
                        goal = "Prepare the presentation",
                        plannedDurationMs = 50_000,
                        blockedApps = setOf("com.example.distraction"),
                        notificationProtectionEnabled = true,
                        bootId = 1,
                    ),
                )

            val started = result as StartSessionResult.Started
            assertEquals("Prepare the presentation", started.session.goal)
            assertEquals(1, blockingController.startedOwners.size)
            assertEquals(1, notificationController.enabledOwners.size)
            assertEquals(1, protectionServiceController.startIfLiveProtectionExistsCallCount)
        }

    @Test
    fun returnsUnavailablePreconditionsBeforePersistingByDefault() =
        runBlocking {
            val sessionRepository = FakeSessionRepository()
            val useCase =
                StartSessionUseCase(
                    sessionRepository = sessionRepository,
                    healthEventRepository = FakeHealthEventRepository(),
                    blockingController = FakeBlockingController(),
                    notificationController = FakeNotificationController(),
                    preconditionEvaluator =
                        preconditionEvaluator(
                            permissionChecker = FakePermissionChecker(accessibilityEnabled = false),
                        ),
                    protectionServiceController = FakeProtectionServiceController(),
                    clock = FakeClock(),
                )

            val result =
                useCase(
                    StartSessionCommand(
                        goal = "Write",
                        plannedDurationMs = 1_000,
                        blockedApps = setOf("com.example.distraction"),
                        notificationProtectionEnabled = false,
                        bootId = 1,
                    ),
                )

            val failure = result as StartSessionResult.PreconditionsNotMet
            assertEquals(Mechanism.APP_BLOCKING, failure.preconditions.single().mechanism)
            assertEquals(HealthReason.ACCESSIBILITY_DISABLED, failure.preconditions.single().reason)
            assertEquals(null, sessionRepository.observeLiveSession().first())
        }

    @Test
    fun recordsUnavailableProtectionWhenUserChoosesToContinue() =
        runBlocking {
            val healthEventRepository = FakeHealthEventRepository()
            val blockingController = FakeBlockingController()
            val useCase =
                StartSessionUseCase(
                    sessionRepository = FakeSessionRepository(),
                    healthEventRepository = healthEventRepository,
                    blockingController = blockingController,
                    notificationController = FakeNotificationController(),
                    preconditionEvaluator =
                        preconditionEvaluator(
                            permissionChecker = FakePermissionChecker(accessibilityConnected = false),
                        ),
                    protectionServiceController = FakeProtectionServiceController(),
                    clock = FakeClock(),
                )

            val result =
                useCase(
                    StartSessionCommand(
                        goal = "Read",
                        plannedDurationMs = 1_000,
                        blockedApps = setOf("com.example.distraction"),
                        notificationProtectionEnabled = false,
                        bootId = 1,
                        allowUnavailableProtection = true,
                    ),
                )

            val started = result as StartSessionResult.Started
            val events =
                healthEventRepository
                    .observeEvents(
                        com.deepwork.app.domain.model.ProtectionOwner(
                            id = started.session.id,
                            type = OwnerType.SESSION,
                        ),
                    ).first()
            assertTrue(started.unavailablePreconditions.isNotEmpty())
            assertEquals(HealthReason.ACCESSIBILITY_NOT_CONNECTED, events.single().reason)
            assertEquals(0, blockingController.startedOwners.size)
        }

    @Test
    fun keepsAppBlockingAvailableWhenAdvancedProtectionIsEnabledAndServiceIsConnected() =
        runBlocking {
            val result =
                preconditionEvaluator(
                    permissionChecker = FakePermissionChecker(advancedProtection = true),
                ).evaluate(
                    appBlockingRequested = true,
                    notificationProtectionRequested = false,
                )

            assertTrue(result.isEmpty())
        }

    private fun preconditionEvaluator(
        permissionChecker: FakePermissionChecker = FakePermissionChecker(),
    ): ProtectionPreconditionEvaluator =
        ProtectionPreconditionEvaluator(
            permissionChecker = permissionChecker,
            settingsRepository = FakeSettingsRepository(Settings(accessibilityConsentAt = 1)),
        )
}
