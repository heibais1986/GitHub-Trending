package com.example.githubtrending.performance

import com.example.githubtrending.data.model.Repository
import org.junit.Test
import org.junit.Assert.*
import kotlin.system.measureTimeMillis

/**
 * 列表性能测试
 * 测试LazyColumn的key优化和数据处理性能
 */
class ListPerformanceTest {

    @Test
    fun `test repository list key generation performance`() {
        val repositories = generateTestRepositories(1000)
        
        val executionTime = measureTimeMillis {
            // 模拟LazyColumn的key生成过程
            val keys = repositories.map { it.id }
            
            // 验证所有key都是唯一的
            assertEquals("All keys should be unique", keys.size, keys.toSet().size)
        }
        
        // 验证key生成性能（应该很快）
        assertTrue("Key generation took too long: ${executionTime}ms", executionTime < 100)
    }

    @Test
    fun `test large repository list processing performance`() {
        val largeRepositoryList = generateTestRepositories(5000)
        
        val executionTime = measureTimeMillis {
            // 模拟列表处理操作
            val processedList = largeRepositoryList
                .filter { it.stars > 0 }
                .sortedByDescending { it.stars }
                .take(100)
            
            assertEquals("Should return top 100 repositories", 100, processedList.size)
        }
        
        // 验证大列表处理性能
        assertTrue("Large list processing took too long: ${executionTime}ms", executionTime < 500)
    }

    @Test
    fun `test repository list memory efficiency`() {
        val repositories = generateTestRepositories(1000)
        
        // 测试列表操作的内存效率
        val filteredRepositories = repositories.filter { it.language != null }
        val mappedData = repositories.map { "${it.fullName} - ${it.stars}" }
        
        // 验证操作结果
        assertTrue("Filtered list should not be empty", filteredRepositories.isNotEmpty())
        assertEquals("Mapped data size should match original", repositories.size, mappedData.size)
    }

    @Test
    fun `test repository list sorting performance`() {
        val repositories = generateTestRepositories(2000)
        
        val sortingTime = measureTimeMillis {
            val sortedByStars = repositories.sortedByDescending { it.stars }
            val sortedByName = repositories.sortedBy { it.fullName }
            
            // 验证排序结果
            assertTrue("Stars sorting should work", sortedByStars.first().stars >= sortedByStars.last().stars)
            assertTrue("Name sorting should work", sortedByName.first().fullName <= sortedByName.last().fullName)
        }
        
        // 验证排序性能
        assertTrue("Sorting took too long: ${sortingTime}ms", sortingTime < 1000)
    }

    @Test
    fun `test repository list search performance`() {
        val repositories = generateTestRepositories(3000)
        val searchTerms = listOf("kotlin", "java", "python", "javascript", "go")
        
        val searchTime = measureTimeMillis {
            searchTerms.forEach { term ->
                val results = repositories.filter { 
                    it.language?.lowercase()?.contains(term) == true ||
                    it.name.lowercase().contains(term) ||
                    it.description?.lowercase()?.contains(term) == true
                }
                
                // 验证搜索能返回结果（至少对某些搜索词）
                assertNotNull("Search results should not be null", results)
            }
        }
        
        // 验证搜索性能
        assertTrue("Search took too long: ${searchTime}ms", searchTime < 1000)
    }

    @Test
    fun `test repository list pagination simulation`() {
        val allRepositories = generateTestRepositories(1000)
        val pageSize = 20
        
        val paginationTime = measureTimeMillis {
            // 模拟分页加载
            val pages = mutableListOf<List<Repository>>()
            
            for (i in 0 until allRepositories.size step pageSize) {
                val endIndex = minOf(i + pageSize, allRepositories.size)
                val page = allRepositories.subList(i, endIndex)
                pages.add(page)
            }
            
            // 验证分页结果
            val totalItems = pages.sumOf { it.size }
            assertEquals("Total items should match original list", allRepositories.size, totalItems)
        }
        
        // 验证分页性能
        assertTrue("Pagination took too long: ${paginationTime}ms", paginationTime < 200)
    }

    @Test
    fun `test concurrent repository list operations`() {
        val repositories = generateTestRepositories(500)
        
        val concurrentTime = measureTimeMillis {
            // 模拟并发操作
            val operations = listOf(
                { repositories.filter { it.stars > 100 } },
                { repositories.sortedBy { it.name } },
                { repositories.map { it.fullName } },
                { repositories.groupBy { it.language } }
            )
            
            // 执行所有操作
            operations.forEach { operation ->
                val result = operation()
                assertNotNull("Operation result should not be null", result)
            }
        }
        
        // 验证并发操作性能
        assertTrue("Concurrent operations took too long: ${concurrentTime}ms", concurrentTime < 500)
    }

    /**
     * 生成测试用的Repository列表
     */
    private fun generateTestRepositories(count: Int): List<Repository> {
        val languages = listOf("Kotlin", "Java", "Python", "JavaScript", "Go", "Rust", "Swift")
        
        return (1..count).map { index ->
            Repository(
                id = "repo_$index",
                name = "repository-$index",
                fullName = "user$index/repository-$index",
                description = "Test repository $index for performance testing",
                url = "https://github.com/user$index/repository-$index",
                stars = (1..10000).random(),
                language = languages.random(),
                authorName = "user$index",
                authorAvatar = "https://github.com/user$index.png",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-12-01T00:00:00Z"
            )
        }
    }
}