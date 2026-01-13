package com.example.bystudents4students.di

import com.example.bystudents4students.data.repository.ChatRepository
import com.example.bystudents4students.data.repository.ChatRepositoryImpl
import com.example.bystudents4students.data.repository.CityRepository
import com.example.bystudents4students.data.repository.CityRepositoryImpl
import com.example.bystudents4students.data.repository.FacultyRepository
import com.example.bystudents4students.data.repository.FacultyRepositoryImpl
import com.example.bystudents4students.data.repository.InterestRepository
import com.example.bystudents4students.data.repository.InterestRepositoryImpl
import com.example.bystudents4students.data.repository.MeetingRepository
import com.example.bystudents4students.data.repository.MeetingRepositoryImpl
import com.example.bystudents4students.data.repository.NotificationRepository
import com.example.bystudents4students.data.repository.NotificationRepositoryImpl
import com.example.bystudents4students.data.repository.StudyProgramImpl
import com.example.bystudents4students.data.repository.StudyProgramRepository
import com.example.bystudents4students.data.repository.SubjectRepository
import com.example.bystudents4students.data.repository.SubjectRepositoryImpl
import com.example.bystudents4students.data.repository.UniversityRepository
import com.example.bystudents4students.data.repository.UniversityRepositoryImpl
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

    @Binds
    @Singleton
    abstract fun bindFacultyRepository(
        facultyImpl: FacultyRepositoryImpl
    ): FacultyRepository

    @Binds
    @Singleton
    abstract fun bindSubjectRepository(
        subjectImpl: SubjectRepositoryImpl
    ): SubjectRepository

    @Binds
    @Singleton
    abstract fun bindUniversityRepository(
        universityImpl: UniversityRepositoryImpl
    ): UniversityRepository

    @Binds
    @Singleton
    abstract fun bindCityRepository(
        impl: CityRepositoryImpl
    ): CityRepository
    
    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        notificationImpl: NotificationRepositoryImpl
    ): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        chatImpl: ChatRepositoryImpl
    ): ChatRepository
}