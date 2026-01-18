package com.example.bystudents4students.ui.meeting_filter

import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.Subject
import com.example.bystudents4students.data.model.University

data class MeetingFilterUiState(
    val title: String = "",
    val activityTypeId: Int? = null,
    val activityTypeName: String? = null,
    val subjectId: Int? = null,
    val gender: String? = null,
    val isOnline: Boolean? = null,
    val groupType: String? = null,
    val date: String? = null,
    val timeFrom: String? = null,
    val timeTo: String? = null,
    val locationQuery: String = "",

    val activityTypes: List<Interest> = emptyList(),
    val universities: List<University> = emptyList(),
    val faculties: List<Faculty> = emptyList(),
    val studyLevels: List<String> = emptyList(),
    val studyPrograms: List<StudyProgram> = emptyList(),
    val studyYears: List<Int> = emptyList(),
    val subjects: List<Subject> = emptyList(),

    val selectedUniversity: University? = null,
    val selectedFaculty: Faculty? = null,
    val selectedStudyLevel: String? = null,
    val selectedStudyProgram: StudyProgram? = null,
    val selectedStudyYear: Int? = null,
    val selectedSubject: Subject? = null,

    val isLoadingUniversities: Boolean = false,
    val isLoadingFaculties: Boolean = false,
    val isLoadingPrograms: Boolean = false,
    val isLoadingYears: Boolean = false,
    val isLoadingSubjects: Boolean = false,
    val errorMessage: String? = null
)