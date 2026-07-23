package com.example.weather.presentation.viewmodel

import com.example.weather.data.local.entity.WeatherAlertEntity
import com.example.weather.domain.repository.WeatherRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AlertViewModelTest {

    private lateinit var viewModel: AlertViewModel
    private val repository: WeatherRepository = mockk(relaxed = true)
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = AlertViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ── initial state ─────────────────────────────────────────────────────────

    @Test
    fun `initial state has empty alerts and zero unread count`() {
        val state = viewModel.uiState.value
        assertTrue(state.alerts.isEmpty())
        assertEquals(0, state.unreadCount)
    }

    // ── loadAlertsForLocation ─────────────────────────────────────────────────

    @Test
    fun `loadAlertsForLocation populates alerts from repository`() = runTest(testDispatcher) {
        val alerts = listOf(buildAlert(id = 1), buildAlert(id = 2))
        coEvery { repository.getWeatherAlerts("51.5,-0.1") } returns flowOf(alerts)

        viewModel.loadAlertsForLocation("51.5,-0.1")
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.alerts.size)
    }

    @Test
    fun `loadAlertsForLocation calculates unread count correctly`() = runTest(testDispatcher) {
        val alerts = listOf(
            buildAlert(id = 1, isRead = false),
            buildAlert(id = 2, isRead = true),
            buildAlert(id = 3, isRead = false)
        )
        coEvery { repository.getWeatherAlerts(any()) } returns flowOf(alerts)

        viewModel.loadAlertsForLocation("40.7,-74.0")
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.unreadCount)
    }

    @Test
    fun `loadAlertsForLocation with all read alerts sets unreadCount to zero`() = runTest(testDispatcher) {
        val alerts = listOf(
            buildAlert(id = 1, isRead = true),
            buildAlert(id = 2, isRead = true)
        )
        coEvery { repository.getWeatherAlerts(any()) } returns flowOf(alerts)

        viewModel.loadAlertsForLocation("40.7,-74.0")
        advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.unreadCount)
        assertEquals(2, viewModel.uiState.value.alerts.size)
    }

    @Test
    fun `loadAlertsForLocation with empty list sets empty state`() = runTest(testDispatcher) {
        coEvery { repository.getWeatherAlerts(any()) } returns flowOf(emptyList())

        viewModel.loadAlertsForLocation("40.7,-74.0")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.alerts.isEmpty())
        assertEquals(0, viewModel.uiState.value.unreadCount)
    }

    @Test
    fun `loadAlertsForLocation passes correct locationKey to repository`() = runTest(testDispatcher) {
        coEvery { repository.getWeatherAlerts("13.08,80.27") } returns flowOf(emptyList())

        viewModel.loadAlertsForLocation("13.08,80.27")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.getWeatherAlerts("13.08,80.27") }
    }

    @Test
    fun `alerts list preserves order from repository (newest first)`() = runTest(testDispatcher) {
        val alerts = listOf(
            buildAlert(id = 3, alertType = "HIGH_UV"),
            buildAlert(id = 2, alertType = "FREEZING"),
            buildAlert(id = 1, alertType = "STRONG_WIND")
        )
        coEvery { repository.getWeatherAlerts(any()) } returns flowOf(alerts)

        viewModel.loadAlertsForLocation("40.7,-74.0")
        advanceUntilIdle()

        assertEquals("HIGH_UV",    viewModel.uiState.value.alerts[0].alertType)
        assertEquals("FREEZING",   viewModel.uiState.value.alerts[1].alertType)
        assertEquals("STRONG_WIND",viewModel.uiState.value.alerts[2].alertType)
    }

    // ── markAlertAsRead ───────────────────────────────────────────────────────

    @Test
    fun `markAlertAsRead calls repository markAlertAsRead`() = runTest(testDispatcher) {
        val alert = buildAlert(id = 5, isRead = false)

        viewModel.markAlertAsRead(alert)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.markAlertAsRead(alert) }
    }

    @Test
    fun `markAlertAsRead passes exact alert object to repository`() = runTest(testDispatcher) {
        val alert = buildAlert(id = 42, alertType = "THUNDERSTORM", severity = "HIGH")

        viewModel.markAlertAsRead(alert)
        advanceUntilIdle()

        coVerify { repository.markAlertAsRead(match { it.id == 42 && it.alertType == "THUNDERSTORM" }) }
    }

    // ── unreadCount edge cases ────────────────────────────────────────────────

    @Test
    fun `unreadCount updates when new alerts flow is emitted`() = runTest(testDispatcher) {
        // First emission: 2 unread
        val firstAlerts = listOf(buildAlert(id = 1, isRead = false), buildAlert(id = 2, isRead = false))
        // Second emission: 1 unread (one marked as read)
        val secondAlerts = listOf(buildAlert(id = 1, isRead = true), buildAlert(id = 2, isRead = false))

        val alertFlow = kotlinx.coroutines.flow.MutableStateFlow(firstAlerts)
        coEvery { repository.getWeatherAlerts(any()) } returns alertFlow

        viewModel.loadAlertsForLocation("40.7,-74.0")
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.unreadCount)

        alertFlow.value = secondAlerts
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.unreadCount)
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private fun buildAlert(
        id: Int = 1,
        alertType: String = "EXTREME_HEAT",
        severity: String = "HIGH",
        isRead: Boolean = false
    ) = WeatherAlertEntity(
        id = id,
        locationKey = "40.7128,-74.0060",
        alertType = alertType,
        message = "Test alert message",
        severity = severity,
        timestamp = System.currentTimeMillis(),
        isRead = isRead
    )
}

