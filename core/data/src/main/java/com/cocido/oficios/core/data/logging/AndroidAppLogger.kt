package com.cocido.oficios.core.data.logging

import android.util.Log
import com.cocido.oficios.core.common.logging.AppLogger
import com.cocido.oficios.core.data.BuildConfig

class AndroidAppLogger : AppLogger {
    override fun d(tag: String, message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(tag, message)
        }
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        if (!BuildConfig.DEBUG) return
        if (throwable != null) {
            Log.e(tag, message, throwable)
        } else {
            Log.e(tag, message)
        }
    }
}
