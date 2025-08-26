package com.yaoyue.smsforward.utils

import com.google.gson.GsonBuilder
import com.google.gson.ToNumberPolicy
import com.google.gson.TypeAdapter
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import java.lang.reflect.Type

class JsonUtil {
    companion object {
        val gson = GsonBuilder()
            .registerTypeAdapter(Long::class.java, LongTypeAdapter())
            .setObjectToNumberStrategy(ToNumberPolicy.BIG_DECIMAL)
//                .registerTypeAdapter(Long::class.java, LongTypeAdapter())
//                .registerTypeAdapter(Long::class.javaObjectType, LongTypeAdapter())
            .create()


        @JvmStatic
        fun <T> fromJson(jsonString: String, type: Type): T {
            return gson.fromJson(jsonString, type)
        }

        @JvmStatic
        fun <T> fromJson(jsonString: String, clazz: Class<T>): T {
            return gson.fromJson(jsonString, clazz)
        }

        @JvmStatic
        inline fun <reified T> toJson(t: T): String {
            return gson.toJson(t)
        }

        @JvmStatic
        inline fun <reified T> toList(jsonString: String): List<T> {
            val listType = TypeToken.getParameterized(List::class.java, T::class.java).type
            return gson.fromJson(jsonString, listType)
        }

        @JvmStatic
        inline fun <reified T> fromJson(jsonString: String): T {
            return gson.fromJson(jsonString, T::class.java)
        }
    }

    //    class LongTypeAdapter : JsonDeserializer<Long>, JsonSerializer<Long> {
//        override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): Long {
//            return when {
//                json.isJsonNull -> 0L
//                json.asJsonPrimitive.isNumber -> json.asLong
//                else -> json.asJsonPrimitive.asString.toLongOrNull() ?: 0L
//            }
//        }
//
//        override fun serialize(src: Long, typeOfT: Type, context: JsonSerializationContext): JsonElement {
//            return JsonPrimitive(src)
//        }
//    }
    class LongTypeAdapter : TypeAdapter<Long>() {
        override fun write(out: JsonWriter, value: Long?) {
            if (value == null) {
                out.nullValue()
            } else {
                out.value(value)
            }
        }

        override fun read(reader: JsonReader): Long? {
            return reader.nextString()?.toLong()
        }

    }
}

