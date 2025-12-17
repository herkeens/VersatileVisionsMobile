package com.example.modelingagency.api

import android.content.Context
import android.content.SharedPreferences
import com.example.modelingagency.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    
    // Base URL - Uses BuildConfig for different environments
    // Development: Uses local IP
    // Production: Uses your cPanel hosting URL
    private val BASE_URL = BuildConfig.API_BASE_URL
    
    private var retrofit: Retrofit? = null
    private var authToken: String? = null
    
    // SharedPreferences for persistent storage
    private const val PREFS_NAME = "auth_prefs"
    private const val KEY_AUTH_TOKEN = "auth_token"
    private const val KEY_USER_ID = "user_id"
    private var sharedPreferences: SharedPreferences? = null
    
    // Initialize with application context
    fun init(context: Context) {
        android.util.Log.d("ApiClient", "Initializing ApiClient with context")
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Load saved token and user ID
        authToken = sharedPreferences?.getString(KEY_AUTH_TOKEN, null)
        currentUserId = sharedPreferences?.getString(KEY_USER_ID, null)
        android.util.Log.d("ApiClient", "Loaded from SharedPreferences - Token: ${authToken?.take(20)}..., UserID: $currentUserId")
    }
    
    // Get Retrofit instance
    private fun getRetrofit(): Retrofit {
        if (retrofit == null) {
            val logging = HttpLoggingInterceptor()
            logging.level = HttpLoggingInterceptor.Level.BODY
            
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
            
            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!
    }
    
    // Get Retrofit instance with authentication
    private fun getAuthenticatedRetrofit(): Retrofit {
        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BODY
        
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val requestBuilder = original.newBuilder()
            
            authToken?.let { token ->
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            
            val request = requestBuilder.build()
            chain.proceed(request)
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
        
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    // Current user ID
    private var currentUserId: String? = null
    
    // Set authentication token
    fun setAuthToken(token: String?) {
        android.util.Log.d("ApiClient", "Setting auth token: ${token?.take(20)}...")
        authToken = token
        // Save to SharedPreferences
        sharedPreferences?.edit()?.putString(KEY_AUTH_TOKEN, token)?.apply()
        android.util.Log.d("ApiClient", "Token saved to SharedPreferences")
        // Reset retrofit to apply new auth token
        retrofit = null
    }
    
    // Get authentication token
    fun getAuthToken(): String? {
        android.util.Log.d("ApiClient", "Getting auth token: ${authToken?.take(20)}...")
        return authToken
    }
    
    // Set current user ID
    fun setUserId(userId: String?) {
        android.util.Log.d("ApiClient", "Setting user ID: $userId")
        currentUserId = userId
        // Save to SharedPreferences
        sharedPreferences?.edit()?.putString(KEY_USER_ID, userId)?.apply()
        android.util.Log.d("ApiClient", "User ID saved to SharedPreferences")
    }
    
    // Get current user ID
    fun getUserId(): String? {
        android.util.Log.d("ApiClient", "Getting user ID: $currentUserId")
        return currentUserId
    }
    
    // Clear authentication token and user ID
    fun clearAuthToken() {
        authToken = null
        currentUserId = null
        // Clear from SharedPreferences
        sharedPreferences?.edit()?.remove(KEY_AUTH_TOKEN)?.remove(KEY_USER_ID)?.apply()
        retrofit = null
    }
    
    // API Services
    fun getAuthApiService(): AuthApiService {
        return getRetrofit().create(AuthApiService::class.java)
    }
    
    fun getUserApiService(): UserApiService {
        return getAuthenticatedRetrofit().create(UserApiService::class.java)
    }
    
    fun getMessageApiService(): MessageApiService {
        return getAuthenticatedRetrofit().create(MessageApiService::class.java)
    }
    
    fun getCastingApiService(): CastingApiService {
        return getRetrofit().create(CastingApiService::class.java)
    }
    
    fun getAuthenticatedCastingApiService(): CastingApiService {
        return getAuthenticatedRetrofit().create(CastingApiService::class.java)
    }
    
    fun getTrainingApiService(): TrainingApiService {
        return getRetrofit().create(TrainingApiService::class.java)
    }
    
    fun getAuthenticatedTrainingApiService(): TrainingApiService {
        return getAuthenticatedRetrofit().create(TrainingApiService::class.java)
    }
    
    fun getPortfolioApiService(): PortfolioApiService {
        return getAuthenticatedRetrofit().create(PortfolioApiService::class.java)
    }
}
