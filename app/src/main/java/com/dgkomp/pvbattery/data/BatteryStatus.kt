package com.dgkomp.pvbattery.data

data class BatteryStatus(
    val percent: Int,
    val timestamp: String?,
    val rawPayload: String
)
