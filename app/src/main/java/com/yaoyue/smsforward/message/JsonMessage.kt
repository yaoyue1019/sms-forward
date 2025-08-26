package com.yaoyue.smsforward.message

import com.yaoyue.smsforward.utils.JsonUtil
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

open class JsonMessage(url: String) : AbstractMessage(url) {
    init {
        addHeader("Content-Type", "application/json")
    }
    var bodyStr: String? = null

    override fun prepare() {
        bodyStr = JsonUtil.toJson(params)
    }

    override fun finishUp(reponse: String?): String? {
        return reponse
    }

    override fun getBody(): RequestBody {
        val mediaType = "application/json".toMediaTypeOrNull()
        return (bodyStr ?: "").toRequestBody(mediaType)
    }

    protected fun setBody(body: String) {
        bodyStr = body
    }

    open val body: String
        get() = bodyStr ?: ""

    override fun getBodyString(): String {
        return JsonUtil.toJson(params)
    }
}