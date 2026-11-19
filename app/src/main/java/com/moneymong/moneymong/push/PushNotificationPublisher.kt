package com.moneymong.moneymong.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.moneymong.moneymong.MainActivity
import com.moneymong.moneymong.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/** 백그라운드·종료 상태에서 받은 알림을 시스템 알림으로 표시한다. */
@Singleton
class PushNotificationPublisher @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val notificationIds = AtomicInteger((System.currentTimeMillis() % Int.MAX_VALUE).toInt())

    fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    fun show(message: PushMessage) {
        if (!canNotify()) return

        val notificationId = notificationIds.incrementAndGet()
        // 런처 아이콘과 같은 진입: singleTask라 실행 중이면 보던 화면으로, 종료 상태면 스플래시부터
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            message.link?.let { putExtra(EXTRA_PUSH_LINK, it) }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_moneymong) // 앱 아이콘 사용 (삼성 One UI는 컬러로 표시)
            .setContentTitle(message.title)
            .setContentText(message.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message.body))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // 권한 확인과 표시 사이에 권한이 회수된 경우: 표시하지 않는다
        }
    }

    private fun canNotify(): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        const val CHANNEL_ID = "moneymong_default"
        private const val CHANNEL_NAME = "머니몽 알림"
        const val EXTRA_PUSH_LINK = "push_link"
    }
}
