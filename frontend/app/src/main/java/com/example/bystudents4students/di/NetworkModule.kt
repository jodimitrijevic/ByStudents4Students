package com.example.bystudents4students.di

import com.example.bystudents4students.data.api.ApiService
import com.example.bystudents4students.data.api.AuthApi
import com.example.bystudents4students.data.api.ChatApi
import com.example.bystudents4students.data.api.FacultyApi
import com.example.bystudents4students.data.api.InterestApi
import com.example.bystudents4students.data.api.MeetingApi
import com.example.bystudents4students.data.api.RatingApi
import com.example.bystudents4students.data.api.NotificationApi
import com.example.bystudents4students.data.api.StudyProgramApi
import com.example.bystudents4students.data.api.SubjectApi
import com.example.bystudents4students.data.api.UniversityApi
import com.example.bystudents4students.data.helpers.AuthAuthentificator
import com.example.bystudents4students.data.helpers.AuthInterceptor
import com.example.bystudents4students.data.repository.RatingRepository
import com.example.bystudents4students.data.repository.RatingRepositoryImpl
import com.example.bystudents4students.data.api.CityApi
import com.example.bystudents4students.data.api.ReportApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RegularRetrofit

@Module
@InstallIn(SingletonComponent :: class)
object NetworkModule {

//    private const val BASE_URL = "http://softeng.pmf.kg.ac.rs:10040/api/"
//private const val BASE_URL = "http://10.0.2.2:5049/api/"
private const val BASE_URL = "http://192.168.1.24:5049/api/"
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    @AuthRetrofit
    fun providePublicOkHttpClient(logging: HttpLoggingInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideAuthenticatedOkHttpClient(
        authInterceptor: AuthInterceptor,
        authenticator: AuthAuthentificator,
        logging: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(authInterceptor)
            .authenticator(authenticator)
            .build()
    }

    private fun createRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    @AuthRetrofit
    fun provideAuthApi(@AuthRetrofit okHttpClient: OkHttpClient): AuthApi {
        return createRetrofit(okHttpClient).create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideApiService(@RegularRetrofit okHttpClient: OkHttpClient): ApiService {
        return createRetrofit(okHttpClient).create(ApiService::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideMeetingApi(@RegularRetrofit okHttpClient: OkHttpClient): MeetingApi {
        return createRetrofit(okHttpClient).create(MeetingApi::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideInterestApi(@RegularRetrofit okHttpClient: OkHttpClient): InterestApi {
        return createRetrofit(okHttpClient).create(InterestApi::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideStudyProgramApi(@RegularRetrofit okHttpClient: OkHttpClient): StudyProgramApi {
        return createRetrofit(okHttpClient).create(StudyProgramApi::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideSubjectApi(@RegularRetrofit okHttpClient: OkHttpClient): SubjectApi {
        return createRetrofit(okHttpClient).create(SubjectApi::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideFacultyApi(@RegularRetrofit okHttpClient: OkHttpClient): FacultyApi {
        return createRetrofit(okHttpClient).create(FacultyApi::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideUniversityApi(@RegularRetrofit okHttpClient: OkHttpClient): UniversityApi {
        return createRetrofit(okHttpClient).create(UniversityApi::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideRatingApi(@RegularRetrofit okHttpClient: OkHttpClient): RatingApi {
        return createRetrofit(okHttpClient).create(RatingApi::class.java)
    }

    @Provides
    @Singleton
    fun provideRatingRepository(
        @RegularRetrofit ratingApi: RatingApi
    ): RatingRepository {
        return RatingRepositoryImpl(ratingApi)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideCityApi(
        @RegularRetrofit okHttpClient: OkHttpClient
    ): CityApi {
        return createRetrofit(okHttpClient).create(CityApi::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideNotificationApi(@RegularRetrofit okHttpClient: OkHttpClient): NotificationApi {
        return createRetrofit(okHttpClient).create(NotificationApi::class.java)
    }
    @Provides
    @Singleton
    @RegularRetrofit
    fun provideChatApi(@RegularRetrofit okHttpClient: OkHttpClient): ChatApi {
        return createRetrofit(okHttpClient).create(ChatApi::class.java)
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideRetrofitInstance(
        @RegularRetrofit okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    @RegularRetrofit
    fun provideReportApi(
        @RegularRetrofit retrofit: Retrofit
    ): ReportApi {
        return retrofit.create(ReportApi::class.java)
    }

}