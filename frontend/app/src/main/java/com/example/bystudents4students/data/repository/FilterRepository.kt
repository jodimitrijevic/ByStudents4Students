package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.ApiService
import com.example.bystudents4students.data.api.CityApi
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterRepository @Inject constructor(
    @RegularRetrofit private val api: ApiService,
    @RegularRetrofit private val cityApi: CityApi
) {
    suspend fun getStudyPrograms(facultyId: Int) =
        api.getStudyProgramsByFaculty(facultyId)

    suspend fun getSubjects(studyProgramId: Int) =
        api.getSubjectsByStudyProgram(studyProgramId)

    suspend fun getActivityTypes(categoryId: Int) =
        api.getActivityTypes(categoryId)
}
