package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.Settings
import com.deepwork.app.domain.testdouble.FakeBlockingController
import com.deepwork.app.domain.testdouble.FakeClock
import com.deepwork.app.domain.testdouble.FakeHealthEventRepository
import com.deepwork.app.domain.testdouble.FakePermissionChecker
import com.deepwork.app.domain.testdouble.FakeQuickBlockRepository
import com.deepwork.app.domain.testdouble.FakeSettingsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class StartQuickBlockUseCaseTest {
    @Test
    fun persistsQuickBlockBeforeStartingBlockingController() =
        runBlocking {
            val quickBlockRepository = FakeQuickBlockRepository()
            val blockingController = FakeBlockingController()
            val useCase =
                StartQuickBlockUseCase(
                    quickBlockRepository = quickBlockRepository,
                    healthEventRepository = FakeHealthEventRepository(),
                    blockingController = blockingController,
                    preconditionEvaluator = preconditionEvaluator(),
                    clock = FakeClock(),
                )
            blockingController.onStartProtecting = { owner ->
                assertNotNull(quickBlockRepository.storedQuickBlock(owner.id))
            }

            val result =
                useCase(
                    StartQuickBlockCommand(
                        durationMs = 60_000,
                        blockedApps = setOf("com.example.distraction"),
                        bootId = 1,
                    ),
                )

            val started = result as StartQuickBlockResult.Started
            assertEquals(60_000L, started.quickBlock.durationMs)
            assertEquals(1, blockingController.startedOwners.size)
        }

    @Test
    fun rejectsQuickBlocksLongerThanTwentyFourHours() =
        runBlocking {
            val useCase =
                StartQuickBlockUseCase(
                    quickBlockRepository = FakeQuickBlockRepository(),
                    healthEventRepository = FakeHealthEventRepository(),
                    blockingController = FakeBlockingController(),
                    preconditionEvaluator = preconditionEvaluator(),
                    clock = FakeClock(),
                )

            val result =
                useCase(
                    StartQuickBlockCommand(
                        durationMs = 24 * 60 * 60 * 1_000L + 1,
                        blockedApps = setOf("com.example.distraction"),
                        bootId = 1,
                    ),
                )

            assertEquals(
                "Quick Block duration cannot exceed 24 hours.",
                (result as StartQuickBlockResult.InvalidRequest).message,
            )
        }

    private fun preconditionEvaluator(): ProtectionPreconditionEvaluator =
        ProtectionPreconditionEvaluator(
            permissionChecker = FakePermissionChecker(),
            settingsRepository = FakeSettingsRepository(Settings(accessibilityConsentAt = 1)),
        )
}
