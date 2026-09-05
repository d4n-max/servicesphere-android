package com.servicesphere.appcheck

import org.junit.Assert.assertEquals
import org.junit.Test

class AppCheckBuildPolicyTest {
    @Test fun `debug variant is the only variant allowed to select debug provider`() {
        assertEquals(AppCheckProviderKind.DEBUG, AppCheckBuildPolicy.providerFor(isDebugBuild = true))
        assertEquals(AppCheckProviderKind.PLAY_INTEGRITY, AppCheckBuildPolicy.providerFor(isDebugBuild = false))
    }
}
