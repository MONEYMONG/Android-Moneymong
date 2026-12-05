package com.moneymong.moneymong.model.push

data class RegisterDeviceTokenRequest(
    val deviceId: String,
    val token: String,
    val platform: String,
)
