package com.servicesphere.analytics

import com.servicesphere.activation.ActivationEvents
import com.servicesphere.activation.ActivationTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class OnboardingAnalyticsTest {
    @Test
    fun `onboarding started is logged once through standard analytics`() {
        val standard = RecordingOnboardingFunnelTracker()
        val activation = RecordingActivationTracker()
        val tracker = OnboardingAnalytics(standard, activation)

        tracker.onboardingStarted()

        assertEquals(listOf("onboarding_started:first_launch"), standard.events)
        assertEquals(emptyList<String>(), activation.events)
    }

    @Test
    fun `demo started intent and demo completed outcome are separate events`() {
        val activation = RecordingActivationTracker()
        val tracker = OnboardingAnalytics(RecordingOnboardingFunnelTracker(), activation)

        tracker.onboardingDemoStarted()
        tracker.onboardingDemoCompleted()

        assertNotEquals(ActivationEvents.ONBOARDING_DEMO_STARTED, ActivationEvents.ONBOARDING_DEMO_COMPLETED)
        assertEquals(
            listOf(ActivationEvents.ONBOARDING_DEMO_STARTED, ActivationEvents.ONBOARDING_DEMO_COMPLETED),
            activation.events
        )
    }

    @Test
    fun `first job started uses first-only activation tracking`() {
        val activation = RecordingActivationTracker()
        val tracker = OnboardingAnalytics(RecordingOnboardingFunnelTracker(), activation)

        tracker.firstJobStarted()

        assertEquals(listOf(ActivationEvents.FIRST_JOB_STARTED), activation.firstEvents)
        assertEquals(emptyList<String>(), activation.events)
    }
}

private class RecordingOnboardingFunnelTracker : OnboardingFunnelTracker {
    val events = mutableListOf<String>()

    override fun onboardingStarted(source: String) {
        events += "onboarding_started:$source"
    }

    override fun onboardingCompleted(source: String, result: String) {
        events += "onboarding_completed:$source:$result"
    }
}

private class RecordingActivationTracker : ActivationTracker {
    val events = mutableListOf<String>()
    val firstEvents = mutableListOf<String>()

    override fun track(event: String, params: Map<String, String>) {
        events += event
    }

    override fun trackFirst(event: String, params: Map<String, String>) {
        firstEvents += event
    }
}
