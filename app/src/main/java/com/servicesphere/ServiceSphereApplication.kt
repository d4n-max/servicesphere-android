package com.servicesphere

import android.app.Application
import com.servicesphere.data.ServiceLocator
import com.servicesphere.appcheck.AppCheckInitializer

class ServiceSphereApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCheckInitializer.install(this)
        ServiceLocator.init(this)
    }
}
