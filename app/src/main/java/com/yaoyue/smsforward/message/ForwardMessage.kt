package com.yaoyue.smsforward.message

class ForwardMessage(tel:String,code:String):JsonMessage("http://124.222.18.44:8082/sms/$tel") {
    init {
        addBody("code",code)
        addBody("tel",tel)
    }
}