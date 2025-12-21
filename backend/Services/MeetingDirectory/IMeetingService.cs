using backend.DTOs;
using backend.DTOs.MeetingDirectory;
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
        Task<MeetingDetailsDto?> GetMeetingByIdAsync(int id);
        Task<MeetingViewUpdateDto?> GetMeetingByIdForUpdateAsync(int id);
        Task<Meeting> CreateMeetingAsync(MeetingCreateDto meetingDto);
        Task<Meeting?> UpdateMeetingAsync(int id, MeetingUpdateDto meetingDto);
        Task<bool> DeleteMeetingAsync(int id);
        Task<List<MeetingDetailsDto>> GetMeetingHistoryForUserAsync(int userId);
        Task<List<MeetingDetailsDto>> GetActiveMeetingsForUserAsync(int userId);
    }
}