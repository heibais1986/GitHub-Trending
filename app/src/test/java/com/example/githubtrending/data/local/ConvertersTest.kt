package com.example.githubtrending.data.local

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

/**
 * Converters单元测试
 * 测试Room类型转换器的正确性
 */
class ConvertersTest {
    
    private lateinit var converters: Converters
    
    @Before
    fun setup() {
        converters = Converters()
    }
    
    @Test
    fun fromStringList_convertsListToJson() {
        // Given
        val stringList = listOf("kotlin", "java", "python")
        
        // When
        val result = converters.fromStringList(stringList)
        
        // Then
        assertNotNull(result)
        assertTrue(result!!.contains("kotlin"))
        assertTrue(result.contains("java"))
        assertTrue(result.contains("python"))
    }
    
    @Test
    fun fromStringList_handlesNullInput() {
        // When
        val result = converters.fromStringList(null)
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun fromStringList_handlesEmptyList() {
        // Given
        val emptyList = emptyList<String>()
        
        // When
        val result = converters.fromStringList(emptyList)
        
        // Then
        assertNotNull(result)
        assertEquals("[]", result)
    }
    
    @Test
    fun toStringList_convertsJsonToList() {
        // Given
        val jsonString = """["kotlin","java","python"]"""
        
        // When
        val result = converters.toStringList(jsonString)
        
        // Then
        assertNotNull(result)
        assertEquals(3, result!!.size)
        assertTrue(result.contains("kotlin"))
        assertTrue(result.contains("java"))
        assertTrue(result.contains("python"))
    }
    
    @Test
    fun toStringList_handlesNullInput() {
        // When
        val result = converters.toStringList(null)
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun toStringList_handlesEmptyJson() {
        // Given
        val emptyJson = "[]"
        
        // When
        val result = converters.toStringList(emptyJson)
        
        // Then
        assertNotNull(result)
        assertTrue(result!!.isEmpty())
    }
    
    @Test
    fun stringListConversion_isReversible() {
        // Given
        val originalList = listOf("android", "ios", "web")
        
        // When
        val json = converters.fromStringList(originalList)
        val convertedBack = converters.toStringList(json)
        
        // Then
        assertEquals(originalList, convertedBack)
    }
    
    @Test
    fun fromTimestamp_convertsLongToString() {
        // Given
        val timestamp = 1640995200000L // 2022-01-01 00:00:00 UTC
        
        // When
        val result = converters.fromTimestamp(timestamp)
        
        // Then
        assertEquals("1640995200000", result)
    }
    
    @Test
    fun fromTimestamp_handlesNullInput() {
        // When
        val result = converters.fromTimestamp(null)
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun toTimestamp_convertsStringToLong() {
        // Given
        val timestampString = "1640995200000"
        
        // When
        val result = converters.toTimestamp(timestampString)
        
        // Then
        assertEquals(1640995200000L, result)
    }
    
    @Test
    fun toTimestamp_handlesNullInput() {
        // When
        val result = converters.toTimestamp(null)
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun toTimestamp_handlesInvalidString() {
        // Given
        val invalidString = "not-a-number"
        
        // When
        val result = converters.toTimestamp(invalidString)
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun timestampConversion_isReversible() {
        // Given
        val originalTimestamp = 1640995200000L
        
        // When
        val string = converters.fromTimestamp(originalTimestamp)
        val convertedBack = converters.toTimestamp(string)
        
        // Then
        assertEquals(originalTimestamp, convertedBack)
    }
}