using backend.DTOs;
using backend.DTOs.MeetingDirectory;
using backend.Models;

namespace backend.Services.MeetingDirectory
{
    public interface IMeetingService
    {
        Task<List<MeetingDetailsDto>> GetAllMeetingsAsync();
        Task<MeetingDetailsDto?> GetMeetingByIdAsync(int id);
        Task<MeetingDetailsDto> CreateMeetingAsync(MeetingCreateUpdateDto meetingDto);
        Task<Meeting?> UpdateMeetingAsync(int id, MeetingCreateUpdateDto meetingDto);
        Task<bool> DeleteMeetingAsync(int id);
        Task<List<MeetingDetailsDto>> GetMeetingHistoryForUserAsync(int userId);
        Task<List<MeetingDetailsDto>> GetActiveMeetingsForUserAsync(int userId);
    }
}