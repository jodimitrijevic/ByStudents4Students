package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.api.MeetingApi
import com.example.bystudents4students.data.api.StudyProgramApi
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.di.RegularRetrofit
import javax.inject.Inject

class StudyProgramImpl @Inject constructor(
    @RegularRetrofit private val studyProgramApi : StudyProgramApi
) : StudyProgramRepository  {
    override suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram> {
        return studyProgramApi.getStudyProgramsByFaculty(facultyId)
    }
}