package io.dev.mapaper

import android.app.Application
import com.mapbox.common.MapboxOptions
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. Initialises the Mapbox SDK with the access token
 * injected at build time via BuildConfig.
 *
 * @HiltAndroidApp triggers Hilt code generation and creates the root application component.
 * All subsequent Hilt injection in Activities, Services, and Fragments depends on this.
 */
@HiltAndroidApp
class MapaperApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Token sourced from local.properties → CI secret → BuildConfig.
        // R8 obfuscates the BuildConfig class in release builds.
        MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN
    }
}
