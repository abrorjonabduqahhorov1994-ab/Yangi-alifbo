package com.example.yangialifbo

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings

// Ilova belgisi bosilganda to'g'ridan-to'g'ri Maxsus imkoniyatlar sozlamasini ochadi
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        finish()
    }
}
