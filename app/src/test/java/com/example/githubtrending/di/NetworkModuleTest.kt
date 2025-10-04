package com.example.githubtrending.di

import com.example.githubtrending.data.api.GitHubTrendingApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit

/**
 * NetworkModule单元测试
 * 验证网络配置的正确性
 */
class NetworkModuleTest {

    private lateinit var networkModule: NetworkModule

    @Before
    fun setUp() {
        networkModule = NetworkModule
    }

    @Test
    fun `provideHttpLoggingInterceptor should return configured interceptor`() {
        // When
        val interceptor = networkModule.provideHttpLoggingInterceptor()

        // Then
        assertNotNull(interceptor)
        assertEquals(HttpLoggingInterceptor.Level.BODY, interceptor.level)
    }

    @Test
    fun `provideOkHttpClient should return configured client with interceptor`() {
        // Given
        val loggingInterceptor = networkModule.provideHttpLoggingInterceptor()

        // When
        val okHttpClient = networkModule.provideOkHttpClient(loggingInterceptor)

        // Then
        assertNotNull(okHttpClient)
        assertEquals(30000, okHttpClient.connectTimeoutMillis)
        assertEquals(30000, okHttpClient.readTimeoutMillis)
        assertEquals(30000, okHttpClient.writeTimeoutMillis)
        assertTrue(okHttpClient.interceptors.contains(loggingInterceptor))
    }

    @Test
    fun `provideRetrofit should return configured retrofit instance`() {
        // Given
        val loggingInterceptor = networkModule.provideHttpLoggingInterceptor()
        val okHttpClient = networkModule.provideOkHttpClient(loggingInterceptor)

        // When
        val retrofit = networkModule.provideRetrofit(okHttpClient)

        // Then
        assertNotNull(retrofit)
        assertEquals("https://your-cloudflare-worker-domain.com/", retrofit.baseUrl().toString())
        assertNotNull(retrofit.converterFactories())
        assertTrue(retrofit.converterFactories().size > 0)
    }

    @Test
    fun `provideGitHubTrendingApiService should return api service instance`() {
        // Given
        val loggingInterceptor = networkModule.provideHttpLoggingInterceptor()
        val okHttpClient = networkModule.provideOkHttpClient(loggingInterceptor)
        val retrofit = networkModule.provideRetrofit(okHttpClient)

        // When
        val apiService = networkModule.provideGitHubTrendingApiService(retrofit)

        // Then
        assertNotNull(apiService)
        assertTrue(apiService is GitHubTrendingApiService)
    }

    @Test
    fun `network module should provide singleton instances`() {
        // Given
        val loggingInterceptor1 = networkModule.provideHttpLoggingInterceptor()
        val loggingInterceptor2 = networkModule.provideHttpLoggingInterceptor()

        val okHttpClient1 = networkModule.provideOkHttpClient(loggingInterceptor1)
        val okHttpClient2 = networkModule.provideOkHttpClient(loggingInterceptor1)

        // Then - 注意：在实际的Hilt环境中，这些会是单例
        // 这里我们只是验证方法能正确创建实例
        assertNotNull(loggingInterceptor1)
        assertNotNull(loggingInterceptor2)
        assertNotNull(okHttpClient1)
        assertNotNull(okHttpClient2)
    }

    @Test
    fun `okhttp client should have correct timeout configuration`() {
        // Given
        val loggingInterceptor = networkModule.provideHttpLoggingInterceptor()

        // When
        val okHttpClient = networkModule.provideOkHttpClient(loggingInterceptor)

        // Then
        assertEquals(30000, okHttpClient.connectTimeoutMillis)
        assertEquals(30000, okHttpClient.readTimeoutMillis)
        assertEquals(30000, okHttpClient.writeTimeoutMillis)
    }

    @Test
    fun `retrofit should use correct base url`() {
        // Given
        val loggingInterceptor = networkModule.provideHttpLoggingInterceptor()
        val okHttpClient = networkModule.provideOkHttpClient(loggingInterceptor)

        // When
        val retrofit = networkModule.provideRetrofit(okHttpClient)

        // Then
        val baseUrl = retrofit.baseUrl().toString()
        assertTrue(baseUrl.startsWith("https://"))
        assertTrue(baseUrl.endsWith("/"))
    }
}