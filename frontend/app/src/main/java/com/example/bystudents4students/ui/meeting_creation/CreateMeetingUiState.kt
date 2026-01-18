package com.example.bystudents4students.ui.meeting_creation

import com.example.bystudents4students.data.model.*

data class CreateMeetingUiState(

    val title: String = "",

    val activityTypes: List<Interest> = emptyList(),
    val selectedActivityType: Interest? = null,

    val universities: List<University> = emptyList(),
    val selectedUniversity: University? = null,
    val isLoadingUniversities: Boolean = false,

    val faculties: List<Faculty> = emptyList(),
    val selectedFaculty: Faculty? = null,
    val isLoadingFaculties: Boolean = false,

    val studyLevels: List<String> = emptyList(),
    val selectedStudyLevel: String? = null,

    val studyPrograms: List<StudyProgram> = emptyList(),
    val selectedStudyProgram: StudyProgram? = null,
    val isLoadingPrograms: Boolean = false,

    val studyYears: List<Int> = emptyList(),
    val selectedStudyYear: Int? = null,
    val isLoadingYears: Boolean = false,

    val subjects: List<Subject> = emptyList(),
    val selectedSubject: Subject? = null,
    val isLoadingSubjects: Boolean = false,
    val subjectError: String? = null,

    val isOnline: Boolean = false,
    val location: String = "",

    val timeFrom: String = "",
    val timeTo: String = "",
    val date: String = "",

    val typeOptions: List<String> = listOf("Javni sastanak", "Privatni sastanak"),
    val selectedType: String = "",

    val groupTypes: List<String> = listOf("1-na-1", "Mala grupa", "Velika grupa"),
    val selectedGroupType: String? = null,
    val participantCount: Int = 2,

    val genderOptions: List<String> = listOf("Nije bitno", "Muško", "Žensko"),
    val selectedGender: String = "",

    val userId: Int = 9,

    val globalError: String? = null,
    val isLoading: Boolean = false,

    val academicInterests: List<Interest> = emptyList(),
    val selectedAcademicInterest: Interest? = null,
    val isLoadingAcademicInterests: Boolean = false
)