package com.dgkomp.pvbattery.data

data class AppSettings(
    val apiUrl: String = "",
    val apiToken: String = "",
    val lowThreshold: Int = 20,
    val highThreshold: Int = 90
)
