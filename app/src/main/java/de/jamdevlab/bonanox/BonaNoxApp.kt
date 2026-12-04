package de.jamdevlab.bonanox

import android.app.Application
import de.jamdevlab.bonanox.lock.ScreenLocker
import de.jamdevlab.bonanox.service.TimerService
import de.jamdevlab.bonanox.service.TimerStore

class BonaNoxApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TimerService.createChannel(this)
        TimerStore.load(this)
        // If the app was killed while the screen timeout was shortened, put it back now.
        ScreenLocker.restoreTimeout(this)
        Surfaces.refresh(this)
    }
}
