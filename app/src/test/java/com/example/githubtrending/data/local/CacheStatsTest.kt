package com.example.githubtrending.data.local

import org.junit.Test
import org.junit.Assert.*

/**
 * CacheStats数据类单元测试
 * 测试缓存统计数据类的正确性
 */
class CacheStatsTest {
    
    @Test
    fun cacheStats_defaultConstructor_hasCorrectDefaults() {
        // When
        val stats = CacheStats()
        
        // Then
        assertEquals(0, stats.totalCount)
        assertEquals(0, stats.validCount)
        assertEquals(0, stats.expiredCount)
        assertFalse(stats.isValid)
    }
    
    @Test
    fun cacheStats_parameterizedConstructor_setsCorrectValues() {
        // When
        val stats = CacheStats(
            totalCount = 10,
            validCount = 7,
            expiredCount = 3,
            isValid = true
        )
        
        // Then
        assertEquals(10, stats.totalCount)
        assertEquals(7, stats.validCount)
        assertEquals(3, stats.expiredCount)
        assertTrue(stats.isValid)
    }
    
    @Test
    fun cacheStats_equality_worksCorrectly() {
        // Given
        val stats1 = CacheStats(
            totalCount = 10,
            validCount = 7,
            expiredCount = 3,
            isValid = true
        )
        val stats2 = CacheStats(
            totalCount = 10,
            validCount = 7,
            expiredCount = 3,
            isValid = true
        )
        val stats3 = CacheStats(
            totalCount = 5,
            validCount = 3,
            expiredCount = 2,
            isValid = false
        )
        
        // Then
        assertEquals(stats1, stats2)
        assertNotEquals(stats1, stats3)
    }
    
    @Test
    fun cacheStats_hashCode_worksCorrectly() {
        // Given
        val stats1 = CacheStats(
            totalCount = 10,
            validCount = 7,
            expiredCount = 3,
            isValid = true
        )
        val stats2 = CacheStats(
            totalCount = 10,
            validCount = 7,
            expiredCount = 3,
            isValid = true
        )
        
        // Then
        assertEquals(stats1.hashCode(), stats2.hashCode())
    }
    
    @Test
    fun cacheStats_toString_containsAllFields() {
        // Given
        val stats = CacheStats(
            totalCount = 10,
            validCount = 7,
            expiredCount = 3,
            isValid = true
        )
        
        // When
        val toString = stats.toString()
        
        // Then
        assertTrue(toString.contains("totalCount=10"))
        assertTrue(toString.contains("validCount=7"))
        assertTrue(toString.contains("expiredCount=3"))
        assertTrue(toString.contains("isValid=true"))
    }
    
    @Test
    fun cacheStats_copy_worksCorrectly() {
        // Given
        val original = CacheStats(
            totalCount = 10,
            validCount = 7,
            expiredCount = 3,
            isValid = true
        )
        
        // When
        val copied = original.copy(validCount = 5, expiredCount = 5)
        
        // Then
        assertEquals(10, copied.totalCount)
        assertEquals(5, copied.validCount)
        assertEquals(5, copied.expiredCount)
        assertTrue(copied.isValid)
        
        // Original should remain unchanged
        assertEquals(7, original.validCount)
        assertEquals(3, original.expiredCount)
    }
}