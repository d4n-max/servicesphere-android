package com.servicesphere.appcheck

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

/** Compiled only into release variants; it has no dependency on the debug provider. */
object AppCheckInitializer {
    fun install(context: Context) {
        check(AppCheckBuildPolicy.providerFor(isDebugBuild = false) == AppCheckProviderKind.PLAY_INTEGRITY)
        FirebaseApp.initializeApp(context)
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance(),
            true
        )
    }
}
