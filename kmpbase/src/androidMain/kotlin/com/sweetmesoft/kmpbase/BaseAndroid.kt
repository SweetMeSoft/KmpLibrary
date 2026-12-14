package com.sweetmesoft.kmpbase

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import java.lang.ref.WeakReference

class BaseAndroid {
    companion object {
        private var applicationContext: Context? = null
        private var currentActivityRef: WeakReference<ComponentActivity>? = null
        private var lifecycleRegistered = false

        fun initSweetMeSoft(context: ComponentActivity) {
            val app = context.application
            applicationContext = app.applicationContext
            currentActivityRef = WeakReference(context)
            context.enableEdgeToEdge()

            if (!lifecycleRegistered) {
                lifecycleRegistered = true
                app.registerActivityLifecycleCallbacks(object :
                    Application.ActivityLifecycleCallbacks {
                    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                        if (activity is ComponentActivity) {
                            currentActivityRef = WeakReference(activity)
                        }
                    }

                    override fun onActivityStarted(activity: Activity) {
                        if (activity is ComponentActivity) {
                            currentActivityRef = WeakReference(activity)
                        }
                    }

                    override fun onActivityResumed(activity: Activity) {
                        if (activity is ComponentActivity) {
                            currentActivityRef = WeakReference(activity)
                        }
                    }

                    override fun onActivityPaused(activity: Activity) {}

                    override fun onActivityStopped(activity: Activity) {}

                    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

                    override fun onActivityDestroyed(activity: Activity) {
                        if (currentActivityRef?.get() === activity) {
                            currentActivityRef = null
                        }
                    }
                })
            }
        }

        fun getCurrentActivity(): ComponentActivity? {
            return currentActivityRef?.get()
        }

        fun getContext(): Context {
            return currentActivityRef?.get()
                ?: applicationContext
                ?: throw IllegalStateException(
                    "BaseAndroid is not initialized. Call BaseAndroid.initSweetMeSoft(this) in MainActivity.onCreate."
                )
        }
    }
}
