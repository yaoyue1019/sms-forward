package com.yaoyue.smsforward.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import android.telephony.SmsMessage
import android.util.Log
import com.yaoyue.smsforward.IForwardBinder
import com.yaoyue.smsforward.R
import com.yaoyue.smsforward.message.ForwardMessage
import com.yaoyue.smsforward.response.BaseResponse
import com.yaoyue.smsforward.response.isSuccess
import com.yaoyue.smsforward.utils.HttpUtil
import com.yaoyue.smsforward.utils.backgroundThread
import java.util.regex.Pattern

class ForwardService : Service() {
    companion object {
        const val STATE_NONE = 0
        const val STATE_RUNNING = 1
        const val STATE_STOPPED = 2
    }

    private lateinit var channel: NotificationChannel
    private var state = STATE_NONE
    private val binder = object : IForwardBinder.Stub() {
        override fun isRunning(): Boolean {
            return state == STATE_RUNNING
        }

        override fun start() {
            if (state == STATE_NONE || state == STATE_STOPPED) {
                startForward()
            }
        }

        override fun stop() {
            if (state == STATE_RUNNING) {
                stopForward()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("ForwardService", "forward service onCreate")
        channel = NotificationChannel(
            "channel_id",
            "短信转发服务通知",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setAllowBubbles(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PRIVATE
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (state == STATE_RUNNING) {
            unregisterSmsReceiver()
        }
        Log.d("ForwardService", "forward service onDestroy")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (state != STATE_RUNNING) {
            startForward()
        }
        return START_STICKY
    }

    private fun startForward() {
        startForeground(
            1, Notification.Builder(this, "channel_id")
                .setContentTitle("短信转发")
                .setContentText("短信转发服务正在运行")
                .setOngoing(true)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setPriority(Notification.PRIORITY_LOW)
                .setCategory(Notification.CATEGORY_SERVICE)
                .setAutoCancel(false)
                .setFlag(Notification.FLAG_NO_CLEAR, true)
                .setFlag(Notification.FLAG_ONGOING_EVENT, true)
                .build()
        )
        registerSmsReceiver()
        state = STATE_RUNNING
    }

    private fun stopForward() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        unregisterSmsReceiver()
        state = STATE_STOPPED
    }

    private fun registerSmsReceiver() {
        val intentFilter = IntentFilter()
        intentFilter.addAction("android.provider.Telephony.SMS_RECEIVED")
        registerReceiver(smsReceiver, intentFilter)
    }

    private fun unregisterSmsReceiver() {
        unregisterReceiver(smsReceiver)
    }

    private val smsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "android.provider.Telephony.SMS_RECEIVED") {
                Log.d("ForwardService", "收到短信广播")
                val pdus = intent.extras?.get("pdus") as Array<*>?
                pdus?.forEach { pdu ->
                    val smsMessage = SmsMessage.createFromPdu(pdu as ByteArray)
                    val sim = intent.extras?.getInt("subscription", -1)
                    val tel = "13000000000"
                    Log.d("ForwardService", "收到短信：发件人=${smsMessage.originatingAddress}, 内容=${smsMessage.messageBody}, sim=${sim}")
                    backgroundThread {
                        if (smsMessage.originatingAddress == "10681556072155840001") {
                            val response: BaseResponse? = HttpUtil.post(ForwardMessage(tel, regCode(smsMessage.messageBody)))
                            if (response.isSuccess()) {
                                Log.d("ForwardService", "短信转发成功")
                            } else {
                                Log.d("ForwardService", "短信转发失败")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun regCode(message: String): String {
        val reg = "(\\d{6})"
        val pattern = Pattern.compile(reg)
        val matcher = pattern.matcher(message)
        if (matcher.find()) {
            return matcher.group(1)
        }
        return ""
    }
}