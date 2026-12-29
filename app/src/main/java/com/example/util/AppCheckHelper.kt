package com.example.util

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

private const val TAG = "AppCheckHelper"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val appCheckInstance = Firebase.appCheck
        appCheckInstance.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )
        Log.d(TAG, "App Check initialized successfully")
    } catch (e: Exception) {
        Log.e(TAG, "Failed to configure App Check", e)
    }
}
