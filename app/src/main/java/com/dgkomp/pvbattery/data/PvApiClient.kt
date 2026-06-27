package com.dgkomp.pvbattery.data

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import kotlin.math.roundToInt

class PvApiClient(
    private val httpClient: OkHttpClient = OkHttpClient()
) {
    fun fetchBatteryStatus(apiUrl: String, apiToken: String): Result<BatteryStatus> {
        if (apiUrl.isBlank()) {
            return Result.failure(IllegalArgumentException("API URL jest puste."))
        }

        return runCatching {
            val requestBuilder = Request.Builder().url(apiUrl)
            if (apiToken.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $apiToken")
            }

            val response = httpClient.newCall(requestBuilder.build()).execute()
            if (!response.isSuccessful) {
                error("Błąd API: HTTP ${response.code}")
            }

            val body = response.body?.string().orEmpty()
            val json = JSONObject(body)

            val value = when {
                json.has("battery_level") -> json.getDouble("battery_level")
                json.has("batteryLevel") -> json.getDouble("batteryLevel")
                json.has("battery_percent") -> json.getDouble("battery_percent")
                json.has("soc") -> json.getDouble("soc")
                else -> error("Brak pola baterii w JSON.")
            }

            BatteryStatus(
                percent = value.roundToInt().coerceIn(0, 100),
                timestamp = json.optString("timestamp").ifBlank { null },
                rawPayload = body
            )
        }
    }
}
