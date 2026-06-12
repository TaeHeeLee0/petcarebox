package com.ssafy.petcarebox.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.fragment.HomeFragment

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "FCMService_싸피"
        // 알림 채널 ID (중요도 높음)
        const val CHANNEL_ID = "petcare_channel_high"
    }

    // 새로운 토큰이 생성될 때 호출
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "onNewToken: $token")
        // 앱 설정에 토큰 저장
        ApplicationClass.sharedPreferencesUtil.setFcmToken(token)
    }

    // 메시지 수신 시 호출
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "onMessageReceived: data=${remoteMessage.data}, notif=${remoteMessage.notification}")

        // 1. 메시지 내용 추출
        // 알림 메시지(notification)가 있으면 그걸 쓰고, 없으면 데이터 메시지(data)의 title/body를 씀
        var title = remoteMessage.notification?.title
        var body = remoteMessage.notification?.body

        // 데이터 메시지로만 왔을 경우 대비
        if (title.isNullOrEmpty()) {
            title = remoteMessage.data["title"] ?: "알림"
        }
        if (body.isNullOrEmpty()) {
            body = remoteMessage.data["body"] ?: "새로운 알림이 도착했습니다."
        }

        // 2. 앱 내 알림판(SharedPreferences)에 저장
        // (제목이나 내용이 있을 때만 저장)
        if (!body.isNullOrEmpty()) {
            val list = ApplicationClass.sharedPreferencesUtil.getNotice()
            // 날짜 포맷은 편의상 현재 시간 등으로 처리하거나, 서버에서 받은 timestamp 사용
            val time = System.currentTimeMillis()
            // 리스트 맨 앞에 추가 (최신순)
            list.add(0, "$title: $body")
            ApplicationClass.sharedPreferencesUtil.setNotice(list)

            // 3. 홈 화면 갱신을 위해 브로드캐스트 전송
            val intent = Intent(HomeFragment.ACTION_NOTICE_UPDATED)
            sendBroadcast(intent)
            Log.d(TAG, "알림판 저장 및 브로드캐스트 전송 완료")
        }

        // 4. 상단 알림(Notification) 띄우기
        sendNotification(title ?: "알림", body ?: "")
    }

    private fun sendNotification(title: String, body: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 오레오(Android 8.0) 이상은 채널 필요
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "펫케어 알림", // 사용자에게 보이는 채널 이름
                NotificationManager.IMPORTANCE_HIGH // ✅ 상단 배너 알림을 위해 HIGH 설정
            ).apply {
                description = "주문 및 예약 알림을 받습니다."
                enableVibration(true)
                setShowBadge(true)
            }
            manager.createNotificationChannel(channel)
        }

        // 알림 클릭 시 이동할 액티비티 설정
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0, // Request Code
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 알림 생성
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.applogo) // ✅ 아이콘 리소스 확인 (없으면 R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body)) // 긴 텍스트 처리
            .setPriority(NotificationCompat.PRIORITY_HIGH) // 구버전 호환용
            .setDefaults(NotificationCompat.DEFAULT_ALL)   // 소리, 진동
            .setAutoCancel(true) // 클릭 시 사라짐
            .setContentIntent(pendingIntent)
            .build()

        // 알림 표시 (ID는 현재 시간 등으로 고유하게 주면 안 겹침)
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}