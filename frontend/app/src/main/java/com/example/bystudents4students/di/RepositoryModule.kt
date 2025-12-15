package com.example.bystudents4students.di

import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.MeetingRepositoryImpl
import com.example.bystudents4students.data.repository.UserRepository
import com.example.bystudents4students.data.repository.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindMeetingRepository(
        impl: MeetingRepositoryImpl
    ): MeetingRepository
}