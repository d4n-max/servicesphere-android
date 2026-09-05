package com.servicesphere.analytics

import com.servicesphere.activation.ActivationEvents
import com.servicesphere.activation.ActivationTracker

interface OnboardingFunnelTracker {
    fun onboardingStarted(source: String)
    fun onboardingCompleted(source: String, result: String)
}

class OnboardingAnalytics(
    private val funnelTracker: OnboardingFunnelTracker,
    private val activationTracker: ActivationTracker
) {
    fun onboardingStarted() {
        funnelTracker.onboardingStarted(source = "first_launch")
    }

    fun onboardingCompleted(source: String) {
        funnelTracker.onboardingCompleted(source = source, result = "completed")
    }

    fun firstJobStarted() {
        activationTracker.trackFirst(ActivationEvents.FIRST_JOB_STARTED)
    }

    fun onboardingDemoStarted() {
        activationTracker.track(ActivationEvents.ONBOARDING_DEMO_STARTED)
    }

    fun onboardingDemoCompleted() {
        activationTracker.track(ActivationEvents.ONBOARDING_DEMO_COMPLETED)
    }
}
