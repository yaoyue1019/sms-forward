package com.yaoyue.smsforward.response

data class BaseResponse(
    val message: String,
    val error: String,
    val code: Int,
)

fun BaseResponse?.isSuccess(): Boolean {
    return this != null && code == 200
}
