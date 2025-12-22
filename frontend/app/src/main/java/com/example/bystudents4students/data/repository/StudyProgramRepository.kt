package com.example.bystudents4students.data.repository

import com.example.bystudents4students.data.model.StudyProgram

interface StudyProgramRepository {
    suspend fun getStudyProgramsByFaculty(facultyId: Int): List<StudyProgram>
}