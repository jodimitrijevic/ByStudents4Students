package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterRepository @Inject constructor(
    private val api: ApiService
) {

    suspend fun getCities() = api.getCities()

    suspend fun getUniversities(cityId: Int) =
        api.getUniversitiesByCity(cityId)

    suspend fun getFaculties(universityId: Int) =
        api.getFacultiesByUniversity(universityId)

    suspend fun getStudyPrograms(facultyId: Int) =
        api.getStudyProgramsByFaculty(facultyId)

    suspend fun getSubjects(studyProgramId: Int) =
        api.getSubjectsByStudyProgram(studyProgramId)

    suspend fun getActivityTypes() =
        api.getActivityTypes()
}
