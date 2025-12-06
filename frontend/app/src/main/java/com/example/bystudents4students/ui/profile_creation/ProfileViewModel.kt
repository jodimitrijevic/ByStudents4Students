package com.example.bystudents4students.ui.profile_creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.StudyProgram
import com.example.bystudents4students.data.model.UserCreateRequest
import com.example.bystudents4students.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(private val userRepository: UserRepository) : ViewModel() {

    val studyPrograms = MutableStateFlow<List<StudyProgram>>(emptyList())
    val interests = MutableStateFlow<List<Interest>>(emptyList())
    val selectedInterestIds = mutableListOf<Int>()

    fun loadData(facultyId: Int) {
        viewModelScope.launch {
            studyPrograms.value = userRepository.getStudyProgramsByFaculty(facultyId)
            interests.value = userRepository.getAllInterests()
        }
    }

    fun toggleInterest(interestId: Int) {
        if (selectedInterestIds.contains(interestId)) selectedInterestIds.remove(interestId)
        else selectedInterestIds.add(interestId)
    }

    fun submitProfile(userId: Int, profileRequest: UserCreateRequest) {
        viewModelScope.launch {
            userRepository.updateUserProfile(userId, profileRequest)
        }
    }
}