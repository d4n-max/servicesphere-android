package com.servicesphere.appcheck

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/** Compiled only into debug variants. Never move this source file into main/. */
object AppCheckInitializer {
    fun install(context: Context) {
        check(AppCheckBuildPolicy.providerFor(isDebugBuild = true) == AppCheckProviderKind.DEBUG)
        FirebaseApp.initializeApp(context)
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance(),
            true
        )
    }
}
