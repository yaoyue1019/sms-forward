package com.yaoyue.smsforward.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

fun mainThread(block: () -> Unit) {
    MainScope().launch {
        block()
    }
}

fun backgroundThread(block: () -> Unit) {
    MainScope().launch(Dispatchers.IO) {
        block()
    }
}
