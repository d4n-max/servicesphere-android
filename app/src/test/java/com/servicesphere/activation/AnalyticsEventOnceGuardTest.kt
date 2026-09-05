package com.servicesphere.activation

import com.servicesphere.data.preferences.AnalyticsOnceStore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsEventOnceGuardTest {
    @Test
    fun `runs action only for first event occurrence`() = runBlocking {
        val guard = AnalyticsEventOnceGuard(InMemoryOnceStore())
        var calls = 0

        val first = guard.runIfFirst(ActivationEvents.FIRST_JOB_CREATED) { calls++ }
        val second = guard.runIfFirst(ActivationEvents.FIRST_JOB_CREATED) { calls++ }

        assertTrue(first)
        assertFalse(second)
        assertEquals(1, calls)
    }

    @Test
    fun `keeps different first events independent`() = runBlocking {
        val guard = AnalyticsEventOnceGuard(InMemoryOnceStore())
        var calls = 0

        assertTrue(guard.runIfFirst(ActivationEvents.FIRST_CLIENT_CREATED) { calls++ })
        assertTrue(guard.runIfFirst(ActivationEvents.FIRST_JOB_CREATED) { calls++ })

        assertEquals(2, calls)
    }

    @Test
    fun `first job started is guarded once`() = runBlocking {
        val guard = AnalyticsEventOnceGuard(InMemoryOnceStore())
        var firebaseLogs = 0

        guard.runIfFirst(ActivationEvents.FIRST_JOB_STARTED) { firebaseLogs++ }
        guard.runIfFirst(ActivationEvents.FIRST_JOB_STARTED) { firebaseLogs++ }

        assertEquals(1, firebaseLogs)
    }

    @Test
    fun `writes first event flag after Firebase logging call`() = runBlocking {
        val order = mutableListOf<String>()
        val guard = AnalyticsEventOnceGuard(InMemoryOnceStore(order))

        guard.runIfFirst(ActivationEvents.FIRST_JOB_CREATED) { order += "firebase_log" }

        assertEquals(listOf("read_flag", "firebase_log", "write_flag"), order)
    }

    @Test
    fun `multiple concurrent trigger paths produce one first event log`() = runBlocking {
        val guard = AnalyticsEventOnceGuard(InMemoryOnceStore())
        var firebaseLogs = 0

        listOf(
            async { guard.runIfFirst(ActivationEvents.FIRST_CLIENT_CREATED) { firebaseLogs++ } },
            async { guard.runIfFirst(ActivationEvents.FIRST_CLIENT_CREATED) { firebaseLogs++ } }
        ).awaitAll()

        assertEquals(1, firebaseLogs)
    }

    @Test
    fun `failed Firebase logging does not write first event flag`() = runBlocking {
        val store = InMemoryOnceStore()
        val guard = AnalyticsEventOnceGuard(store)

        runCatching {
            guard.runIfFirst(ActivationEvents.FIRST_JOB_CREATED) { error("Firebase unavailable") }
        }
        var retryLogs = 0
        val retried = guard.runIfFirst(ActivationEvents.FIRST_JOB_CREATED) { retryLogs++ }

        assertTrue(retried)
        assertEquals(1, retryLogs)
    }
}

private class InMemoryOnceStore(
    private val order: MutableList<String>? = null
) : AnalyticsOnceStore {
    private val tracked = mutableSetOf<String>()

    override suspend fun isAnalyticsEventTracked(eventName: String): Boolean {
        order?.add("read_flag")
        return eventName in tracked
    }

    override suspend fun markAnalyticsEventTracked(eventName: String) {
        order?.add("write_flag")
        tracked += eventName
    }
}
