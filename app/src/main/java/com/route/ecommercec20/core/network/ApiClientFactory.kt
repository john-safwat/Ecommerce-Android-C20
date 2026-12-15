//package com.route.ecommercec20.core.network
//
//import com.chuckerteam.chucker.api.ChuckerInterceptor
//import com.route.ecommercec20.CommerceApp
//import com.route.ecommercec20.features.auth.data.datasource.api.AuthApiClient
//import okhttp3.OkHttpClient
//import okhttp3.logging.HttpLoggingInterceptor
//import retrofit2.Retrofit
//import retrofit2.converter.gson.GsonConverterFactory
//
//object ApiClientFactory {
//    private const val BASE_URL = "https://ecommerce.routemisr.com"
//
//    private val client = OkHttpClient().newBuilder()
//        .addInterceptor(HttpLoggingInterceptor().apply {
//            level = HttpLoggingInterceptor.Level.BODY
//        })
//        .addInterceptor(HttpLoggingInterceptor().apply {
//            level = HttpLoggingInterceptor.Level.HEADERS
//        })
//        .addInterceptor(ChuckerInterceptor(CommerceApp.appContext))
//        .build()
//
//    private val apiClient: Retrofit by lazy {
//        Retrofit.Builder().baseUrl(BASE_URL).addConverterFactory(GsonConverterFactory.create())
//            .client(client).build()
//    }
//
//    val authApiClient: AuthApiClient by lazy { apiClient.create(AuthApiClient::class.java) }
//}