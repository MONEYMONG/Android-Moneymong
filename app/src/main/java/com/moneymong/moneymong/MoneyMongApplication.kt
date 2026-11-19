package com.moneymong.moneymong

import android.app.Application
import com.kakao.sdk.common.KakaoSdk
import com.moneymong.moneymong.push.PushNotificationPublisher
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MoneyMongApplication : Application() {

    @Inject lateinit var pushNotificationPublisher: PushNotificationPublisher

    override fun onCreate() {
        super.onCreate()

        val NATIVE_APP_KEY = BuildConfig.NATIVE_APP_KEY
        KakaoSdk.init(this, NATIVE_APP_KEY)

        pushNotificationPublisher.createChannel()
    }
}
