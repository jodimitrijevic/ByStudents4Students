using backend.DTOs;
using backend.DTOs.MeetingDirectory;
using backend.DTOs.UserDirectory;
using backend.Models;

namespace backend.Services.MeetingDirectory
{
    public interface IMeetingService
    {
        // Task<List<Meeting>> GetAllMeetingsAsync();
        // Task<Meeting?> GetMeetingByIdAsync(int id);
        // Task<Meeting> CreateMeetingAsync(MeetingCreateDto meetingDto);
        // Task<Meeting?> UpdateMeetingAsync(int id, MeetingCreateDto meetingDto); 
        Task<List<MeetingDetailsDto>> GetAllMeetingsAsync();
        Task<MeetingViewDTO?> GetMeetingByIdAsync(int id);
        Task<MeetingViewUpdateDto?> GetMeetingByIdForUpdateAsync(int id);
        Task<Meeting> CreateMeetingAsync(MeetingCreateDto meetingDto);
        Task<bool> UpdateMeetingAsync(int id, MeetingUpdateDto dto);
        Task<bool> DeleteMeetingAsync(int id);
        Task<List<MeetingDetailsDto>> GetMeetingHistoryForUserAsync(int userId);
        Task<MeetingHistoryDetailsDto?> GetMeetingHistoryDetailsByIdAsync(int id);
        Task<List<MeetingViewDTO>> GetActiveMeetingsForUserAsync(int userId);
        Task<List<MeetingParticipantDto>> GetParticipantsAsync(int meetingId);
        Task<bool> RemoveParticipantAsync(int meetingId, int userId);
        Task<List<MeetingParticipantDto>> GetRequestsAsync(int meetingId);
        Task<bool> RemoveRequestAsync(int meetingId, int userId);
        Task<List<RecommendedMeetingDto>> GetRecommendedMeetingsForUserAsync(int userId);
        Task<List<RecommendedMeetingDto>> GetFilteredRecommendedMeetingsAsync(int userId, RecommendedMeetingFilter filters);
        Task<bool> IsUserMeetingMemberAsync(int meetingId);
        Task AddUserToPublicMeetingNavigationAsync(int meetingId);
        Task<bool> InviteUsersAsync(InviteRequest request);
        Task AddUserToPrivateMeetingNavigationAsync(int meetingId);
    }
}