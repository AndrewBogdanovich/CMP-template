package com.template.app.feature.example

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** Fake implementation of the contract — this is the pattern to copy when testing against [ExampleRepository]. */
@OptIn(ExperimentalTime::class)
private class FakeExampleRepository : ExampleRepository {
    private val cached = MutableStateFlow<List<ExampleItem>>(emptyList())
    private val updatedAt = MutableStateFlow<Instant?>(null)
    var shouldFail = false

    override fun observeCached(): Flow<List<ExampleItem>> = cached
    override val lastUpdatedAt: Flow<Instant?> = updatedAt

    override suspend fun refresh(): Result<ExampleItem> {
        if (shouldFail) return Result.failure(IllegalStateException("boom"))
        val now = Instant.fromEpochMilliseconds(1_000)
        val item = ExampleItem(id = 1, content = "fake-content", fetchedAt = now)
        cached.value = listOf(item)
        updatedAt.value = now
        return Result.success(item)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun refreshSucceedsWithItems() = runTest(testDispatcher) {
        val viewModel = ExampleViewModel(FakeExampleRepository())

        viewModel.uiState.test {
            assertIs<ExampleUiState.Loading>(awaitItem())
            val success = assertIs<ExampleUiState.Success>(awaitItem())
            assertEquals(1, success.items.size)
            assertEquals("fake-content", success.items.first().content)
        }
    }

    @Test
    fun refreshFailurePropagatesError() = runTest(testDispatcher) {
        val repository = FakeExampleRepository().apply { shouldFail = true }
        val viewModel = ExampleViewModel(repository)

        viewModel.uiState.test {
            assertIs<ExampleUiState.Loading>(awaitItem())
            val error = assertIs<ExampleUiState.Error>(awaitItem())
            assertEquals("boom", error.message)
        }
    }
}
