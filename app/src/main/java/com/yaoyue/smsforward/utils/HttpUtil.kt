package com.yaoyue.smsforward.utils

import android.net.Uri
import android.util.Log
import com.yaoyue.smsforward.message.AbstractMessage
import com.yaoyue.smsforward.message.JsonMessage
import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URLEncoder
import java.util.Objects
import java.util.concurrent.TimeUnit

object HttpUtil {
    //    private const val sourcekey = "0lbVl9KHHLKsZqjY"
    private const val CONNECT_TIMEOUT = 10L
    private const val READ_TIMEOUT = 30L
    private const val WRITE_TIMEOUT = 30L
//    val SSLParams = SSLUtil.getSslSocketFactory(null, null, null);

    fun get(url: String, headers: Map<String, String>? = null, params: Map<String, Any>? = null): String? {
        val client = OkHttpClient.Builder()
//            .sslSocketFactory(SSLParams.sSLSocketFactory, SSLParams.trustManager)
            .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
            .build()
        val request = Request.Builder()
            .url(makeGetUrl(url, params))
            .get()
            .headers(getHeaders(headers))
            .addHeader("Content-Type", "application/json")
            .build()
//        val response: Response?
        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val httpBody = String(response.body!!.bytes())
                Log.d("http", "get url=${url},header= ${JsonUtil.toJson(headers)},body=${JsonUtil.toJson(params)},response=${httpBody}")
                return httpBody
            } else {
                Log.w("http", "${response.networkResponse},header= ${JsonUtil.toJson(headers)},body=${JsonUtil.toJson(params)}")
            }
        } catch (e: java.lang.Exception) {
            Log.w("http", "get exception:$url:$e")
        }
        return null
    }

    fun post(url: String, headers: Map<String, String>? = null, requestBody: RequestBody): String? {
        val client = OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
            .build()
        val requestHeader = getHeaders(headers)
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .headers(requestHeader)
            .build()
        val response = client.newCall(request).execute()
        val httpBody = String(response.body!!.bytes())
        if (response.isSuccessful) {
            Log.d("http", "response=${httpBody}")
            return httpBody
        } else {
            Log.w("http", "response=${response.code},${httpBody}")
            throw NetworkException(response.code, httpBody)
        }
    }

    private fun getHeaders(header: Map<String, String?>?): Headers {
        val builder = Headers.Builder()
        if (header != null) {
            for (key in header.keys) {
                header[key]?.apply { builder.add(key, this) }
            }
        }
        return builder.build()
    }

    private fun makeGetUrl(url: String, params: Map<String, Any>?): String {
        val argBuilder = StringBuilder()
        if (params != null) {
            for (key in params.keys) {
                argBuilder.append("&$key=${params[key]}")
            }
        }
        val arg = argBuilder.toString().let {
            URLEncoder.encode(if (it.isEmpty()) it else it.substring(1), "UTF-8")
        }
        return if (url.contains("?")) "$url&$arg" else "$url?$arg"
    }

    inline fun <reified R> post(msg: AbstractMessage): R? {
        return post(msg, R::class.java)
    }

    inline fun <reified R> safePost(msg: AbstractMessage): R? {
        return try {
            post(msg)
        } catch (e: Exception) {
            null
        }
    }

    inline fun <reified R> post(msg: AbstractMessage, clazz: Class<R>): R? {
        msg.prepare()
        try {
            Log.d("http", "post url=${msg.url},body=${msg.getBodyString()},header= ${JsonUtil.toJson(msg.headers)}")
            val str = post(msg.url, msg.headers, msg.getBody())
            return toObject(msg.finishUp(str), clazz)
        } catch (e: Exception) {
            Log.w("http", "post url=${msg.url},body=${msg.getBodyString()},error=${e},header= ${JsonUtil.toJson(msg.headers)}")
            return null
        }
    }

    inline fun <reified R> get(msg: JsonMessage): R? {
        return get(msg, R::class.java)
    }

    inline fun <reified R> get(msg: JsonMessage, resp: Class<R>): R? {
        msg.prepare()
        val str = try {
            get(msg.url, msg.headers, msg.params)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
        return toObject(str, resp)
    }

    fun <R> toObject(string: String?, clazz: Class<R>): R? {
        return if (string == null) {
            null
        } else if (clazz == String::class.java) {
            string as R
        } else {
            JsonUtil.fromJson(string, clazz)
        }
    }

    fun testConnection(url: String, method: String = "post", body: RequestBody? = null, timeout: Long = 5): Boolean {
        val client = OkHttpClient.Builder()
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .writeTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout, TimeUnit.SECONDS)
            .build()
        val request = Request.Builder().url(url)
            .apply {
                val requestBody: RequestBody = body ?: RequestBody.create(null, "")
                when (method.lowercase()) {
                    "post" -> this.post(requestBody)
                    "get" -> get()
                    "put" -> put(requestBody)
                    "delete" -> delete(requestBody)
                }
            }
            .build()
        return try {
            client.newCall(request).execute().close()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun getContentSize(url: String, headers: Headers? = null): Long {
        val okHttpClient = OkHttpClient.Builder()
//            .sslSocketFactory(HttpsTrustManager.createSSLSocketFactory(), HttpsTrustManager())
//            .hostnameVerifier(HttpsTrustManager.TrustAllHostnameVerifier())
            .build()
        val request = Request.Builder()
            .apply {
                val headerBuilder = Headers.Builder()
                    .add("Host", Objects.requireNonNull<String?>(Uri.parse(url).buildUpon().build().host))
                    .add("Range", "bytes=0-0")
                    .add("Access-Control-Expose-Headers", "Content-Range")
                    .apply {
                        if (headers != null) {
                            addAll(headers)
                        }
                    }
                headers(headerBuilder.build())
            }
            .get()
            .url(url)
            .build()
        val response = okHttpClient.newCall(request).execute()
        return if (response.isSuccessful) {
            val contentRange = response.header("Content-Range")!!
            val regex = "/(\\d+)$".toRegex()
            val matchResult = regex.find(contentRange)
            matchResult?.groups?.get(1)?.value?.toLong() ?: -1
        } else {
            -1
        }
    }

    fun ping(url: String): Int {
        val process = Runtime.getRuntime().exec("ping -c 1 -w 500 $url")
        val bufferReader = BufferedReader(InputStreamReader(process.inputStream))
        bufferReader.readLine()
        val line = bufferReader.readLine()
        if (line.isNullOrEmpty()) {
            return -1
        }
        val reg = Regex("time=(\\d+\\.\\d+)")
        val match = reg.find(line)
        return if (match != null) {
            (match.groupValues[1].toFloat() * 1000).toInt()
        } else {
            -1
        }
    }
}

class NetworkException(val code: Int, message: String) : Exception(message)
