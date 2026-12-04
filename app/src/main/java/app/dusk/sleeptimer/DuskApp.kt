package app.dusk.sleeptimer

import android.app.Application
import app.dusk.sleeptimer.service.TimerService
import app.dusk.sleeptimer.service.TimerStore

class DuskApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TimerService.createChannel(this)
        TimerStore.load(this)
    }
}
