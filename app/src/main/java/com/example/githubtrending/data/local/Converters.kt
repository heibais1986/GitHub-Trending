package com.example.githubtrending.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Room类型转换器
 * 用于将复杂数据类型转换为Room数据库支持的基本类型
 */
class Converters {
    
    private val gson = Gson()
    
    /**
     * 将字符串列表转换为JSON字符串存储
     */
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return if (value == null) null else gson.toJson(value)
    }
    
    /**
     * 将JSON字符串转换为字符串列表
     */
    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return if (value == null) null else {
            val listType = object : TypeToken<List<String>>() {}.type
            gson.fromJson(value, listType)
        }
    }
    
    /**
     * 将Long时间戳转换为字符串（如果需要）
     */
    @TypeConverter
    fun fromTimestamp(value: Long?): String? {
        return value?.toString()
    }
    
    /**
     * 将字符串转换为Long时间戳（如果需要）
     */
    @TypeConverter
    fun toTimestamp(value: String?): Long? {
        return try {
            value?.toLong()
        } catch (e: NumberFormatException) {
            null
        }
    }
}