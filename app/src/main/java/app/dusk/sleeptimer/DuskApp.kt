package app.dusk.sleeptimer

import android.app.Application
import app.dusk.sleeptimer.lock.ScreenLocker
import app.dusk.sleeptimer.service.TimerService
import app.dusk.sleeptimer.service.TimerStore

class DuskApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TimerService.createChannel(this)
        TimerStore.load(this)
        // If the app was killed while the screen timeout was shortened, put it back now.
        ScreenLocker.restoreTimeout(this)
        Surfaces.refresh(this)
    }
}
