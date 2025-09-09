package com.streamz.local

import android.content.Context
import android.content.SharedPreferences

class FirstLaunchManager(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("streamz_prefs", Context.MODE_PRIVATE)
    private val FIRST_LAUNCH_KEY = "is_first_launch"
    
    fun isFirstLaunch(): Boolean {
        return prefs.getBoolean(FIRST_LAUNCH_KEY, true)
    }
    
    fun markFirstLaunchComplete() {
        prefs.edit().putBoolean(FIRST_LAUNCH_KEY, false).apply()
    }
    
    fun resetFirstLaunch() {
        prefs.edit().putBoolean(FIRST_LAUNCH_KEY, true).apply()
    }
}
