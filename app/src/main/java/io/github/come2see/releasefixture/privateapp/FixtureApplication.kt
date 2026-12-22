package io.github.come2see.releasefixture.privateapp

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch

/** Registers the app's spatial containers before any activity uses them. */
class FixtureApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
