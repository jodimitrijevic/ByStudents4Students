package com.example.bystudents4students.ui.meeting_creation

import com.example.bystudents4students.data.model.Faculty
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.Subject
import com.example.bystudents4students.data.model.University

data class CreateMeetingUiState(
    val title: String = "",

    val activityTypes: List<Interest> = emptyList(),
    val selectedActivityType: Interest? = null,

    val universities: List<University> = emptyList(),
    val selectedUniversity: University? = null,

    val faculties: List<Faculty> = emptyList(),
    val selectedFaculty: Faculty? = null,

    val studyLevels: List<String> = emptyList(),
    val selectedStudyLevel: String? = null,

    val studyPrograms: List<StudyProgram> = emptyList(),
    val selectedStudyProgram: StudyProgram? = null,

    val studyYears: List<Int> = emptyList(),
    val selectedStudyYear: Int? = null,

    val subjects: List<Subject> = emptyList(),
    val selectedSubject: Subject? = null,

    val meetingMode: String? = null,

    val location: String = "",

    val timeFrom: String = "",
    val timeTo: String = "",
    val date: String = "",

    val typeOptions: List<String> = listOf("Javni sastanak", "Privatni sastanak"),
    val selectedType: String = "Javni sastanak",

    val groupTypes: List<String> = listOf("1-na-1", "Mala grupa", "Velika grupa"),
    val selectedGroupType: String? = null,
    val participantCount: Int = 2,

    val genderOptions: List<String> = listOf("Nije bitno", "Muško", "Žensko"),
    val selectedGender: String = "Nije bitno",

    val userId: Int = 1
)