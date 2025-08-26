package com.yaoyue.smsforward.message

import okhttp3.RequestBody
import java.io.UnsupportedEncodingException
import java.net.URLEncoder
import java.util.UUID

/**
 * 消息基类
 * Create by Yaoyue1019 on 2022/4/29 - 16:11
 */
abstract class AbstractMessage(private var originUrl: String) {
    var params: MutableMap<String, Any> = HashMap()
    var headers: MutableMap<String, String> = HashMap()
    protected var urlParams: MutableMap<String, String> = HashMap()
    protected var requestCode = 0

    abstract fun prepare()

    abstract fun finishUp(response: String?): String?

    abstract fun getBody(): RequestBody

    protected fun addHeader(key: String, value: Any?) {
        if (value != null) {
            headers[key] = value.toString()
        }
    }

    protected fun addHeaders(headers: MutableMap<String?, Any?>?) {
        if (headers != null) {
            for (key in headers.keys) {
                val value = headers[key]
                if (value != null) {
                    headers[key] = value
                }
            }
        }
    }

    protected fun addBody(key: String, value: Any?) {
        if (value == null) {
            params.remove(key)
        } else {
            params[key] = value
        }
    }

    protected fun addBody(map: Map<String, Any>?) {
        params.putAll(map!!)
    }

    open fun getBodyString(): String{
        return ""
    }

    val url: String
        get() {
            return if (urlParams.isEmpty()) {
                originUrl
            } else {
                val buffer = StringBuffer()
                for (key in urlParams.keys) {
                    try {
                        val encodeParam = URLEncoder.encode(urlParams[key], "UTF-8")
                        buffer.append("&")
                            .append(key)
                            .append("=")
                            .append(encodeParam)
                    } catch (e: UnsupportedEncodingException) {
                        throw RuntimeException(e)
                    }
                }
                val param = buffer.toString()
                originUrl + if (param.contains("?")) param else "?" + param.substring(1)
            }
        }

    protected fun addUrlParam(key: String, value: String) {
        urlParams[key] = value
    }

    protected fun getUUID(): String {
        return UUID.randomUUID().toString().replace("-", "")
    }

//    private val genericClass: Class<T>
//        get() = (javaClass.genericSuperclass as ParameterizedType).actualTypeArguments[0] as Class<T>
}