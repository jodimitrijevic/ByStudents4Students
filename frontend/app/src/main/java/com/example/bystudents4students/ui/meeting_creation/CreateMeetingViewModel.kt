import androidx.lifecycle.ViewModel
import com.example.bystudents4students.data.model.Interest
import com.example.bystudents4students.data.model.Subject
import com.example.bystudents4students.ui.meeting_creation.CreateMeetingUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class CreateMeetingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CreateMeetingUiState())
    val uiState: StateFlow<CreateMeetingUiState> = _uiState

    fun setTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun setActivityTypes(types: List<Interest>) {
        _uiState.value = _uiState.value.copy(activityTypes = types)
    }

    fun selectActivityType(activityType: Interest?) {
        _uiState.value = _uiState.value.copy(selectedActivityType = activityType, selectedSubject = null)
    }

    fun setSubjects(subjects: List<Subject>) {
        _uiState.value = _uiState.value.copy(subjects = subjects)
    }

    fun selectSubject(subject: Subject?) {
        _uiState.value = _uiState.value.copy(selectedSubject = subject)
    }

    fun setMeetingMode(mode: String?) {
        _uiState.value = _uiState.value.copy(meetingMode = mode)
    }

    fun setLocation(location: String) {
        _uiState.value = _uiState.value.copy(location = location)
    }

    fun selectOnlineApp(app: String?) {
        _uiState.value = _uiState.value.copy(selectedOnlineApp = app)
    }

    fun setTimeFrom(time: String) {
        _uiState.value = _uiState.value.copy(timeFrom = time)
    }

    fun setTimeTo(time: String) {
        _uiState.value = _uiState.value.copy(timeTo = time)
    }

    fun setDate(newDate: String) {
        _uiState.value = _uiState.value.copy(date = newDate)
    }

    fun setParticipantCount(count: Int) {
        _uiState.value = _uiState.value.copy(participantCount = count)
    }

    fun selectGender(gender: String) {
        _uiState.value = _uiState.value.copy(selectedGender = gender)
    }

    fun selectGroupType(type: String) {
        _uiState.update { state ->
            val count = when (type) {
                "1-na-1" -> 2
                "Mala grupa" -> state.participantCount.coerceIn(2, 5)
                "Velika grupa" -> state.participantCount.coerceAtLeast(6)
                else -> state.participantCount
            }

            state.copy(
                selectedGroupType = type,
                participantCount = count
            )
        }
    }
}