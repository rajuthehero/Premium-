
package com.sruthistudio.manager

import android.app.Application
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.sruthistudio.manager.util.BackupScheduler

class SruthiStudioApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        ProcessLifecycleOwner.get().lifecycle.addObserver(
            LifecycleEventObserver { _, event ->

                if (event == Lifecycle.Event.ON_START) {

                    val account =
                        GoogleSignIn.getLastSignedInAccount(this)

                    if (account != null) {
                        BackupScheduler.schedule(this)
                    }
                }

                if (event == Lifecycle.Event.ON_STOP) {

                    val account =
                        GoogleSignIn.getLastSignedInAccount(this)

                    if (account != null) {
                        BackupScheduler.backupNow(this)
                    }
                }
            }
        )
    }
}
