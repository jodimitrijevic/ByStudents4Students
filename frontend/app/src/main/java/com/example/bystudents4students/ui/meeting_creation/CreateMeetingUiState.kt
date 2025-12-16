package com.example.bystudents4students.ui.meeting_creation

import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.Subject

data class CreateMeetingUiState(
    val title: String = "",

    val activityTypes: List<Interest> = emptyList(),
    val selectedActivityType: Interest? = null,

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

    val userId: Int = 5
)