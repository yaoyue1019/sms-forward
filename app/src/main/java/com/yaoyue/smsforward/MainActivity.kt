package com.yaoyue.smsforward

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yaoyue.smsforward.service.ForwardService
import com.yaoyue.smsforward.service.ForwardService.Companion.STATE_NONE
import com.yaoyue.smsforward.service.ForwardService.Companion.STATE_RUNNING
import com.yaoyue.smsforward.service.ForwardService.Companion.STATE_STOPPED
import com.yaoyue.smsforward.ui.theme.SmsForwardTheme

class MainActivity : ComponentActivity() {
    private var binder: IForwardBinder? = null

    private val forwardServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            binder = service as IForwardBinder
            bindState.value = if (binder!!.isRunning) {
                STATE_RUNNING
            } else {
                STATE_STOPPED
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            binder = null
            bindState.value = STATE_NONE
        }
    }

    private val bindState = mutableStateOf(STATE_NONE)

    private val necessaryPermissions = arrayOf(
        Manifest.permission.POST_NOTIFICATIONS,
        Manifest.permission.READ_SMS,
        Manifest.permission.RECEIVE_SMS
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
        bindForwardService()
        enableEdgeToEdge()
        setContent {
            SmsForwardTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeUI(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unbindService(forwardServiceConnection)
    }

    private fun bindForwardService() {
        val intent = Intent(this, ForwardService::class.java)
        if(!isServiceRunning(ForwardService::class.java)) {
            startForegroundService(intent)
        }
        bindService(intent, forwardServiceConnection, Context.BIND_AUTO_CREATE)
    }

    private fun isServiceRunning(serviceClass: Class<*>): Boolean {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        for (service in activityManager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }

    private fun checkNecessaryPermissions(): Boolean {
        val requestPermissions = mutableListOf<String>()
        necessaryPermissions.forEach {
            if (checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions.add(it)
            }
        }
        if (requestPermissions.isNotEmpty()) {
            requestPermissions(requestPermissions.toTypedArray(), 1002)
            return false
        }
        return true
    }

    @Composable
    fun HomeUI(modifier: Modifier = Modifier) {
        Button(onClick = {
            if (bindState.value == STATE_RUNNING) {
                binder?.stop()
            } else {
                if (checkNecessaryPermissions()) {
                    binder?.start()
                }
            }
            bindState.value = if (bindState.value == STATE_RUNNING) STATE_STOPPED else STATE_RUNNING
        }, modifier = modifier) { Text(if (bindState.value == STATE_RUNNING) "停止" else "启动") }
    }

    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {
        SmsForwardTheme {
            HomeUI()
        }
    }
}

