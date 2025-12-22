package com.example.bystudents4students.di

import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.InterestRepositoryImpl
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.MeetingRepositoryImpl
import com.example.bystudents4students.data.repository.StudyProgramImpl
import com.example.bystudents4students.data.repository.StudyProgramRepository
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

    @Binds
    @Singleton
    abstract fun bindStudyProgramRepository(
        studyProgramRepositoryImpl: StudyProgramImpl
    ): StudyProgramRepository

    @Binds
    @Singleton
    abstract fun bindInterestRepository(
        studyProgramRepositoryImpl: InterestRepositoryImpl
    ): InterestRepository

}