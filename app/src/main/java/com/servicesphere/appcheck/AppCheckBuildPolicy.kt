package com.servicesphere.appcheck

/** Pure policy kept separate from Firebase so release selection is unit-testable. */
enum class AppCheckProviderKind { DEBUG, PLAY_INTEGRITY }

object AppCheckBuildPolicy {
    fun providerFor(isDebugBuild: Boolean): AppCheckProviderKind =
        if (isDebugBuild) AppCheckProviderKind.DEBUG else AppCheckProviderKind.PLAY_INTEGRITY
}
