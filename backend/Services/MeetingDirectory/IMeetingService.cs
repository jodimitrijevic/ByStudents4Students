using backend.Models;
using backend.DTOs.MeetingDirectory;

namespace backend.Services.MeetingDirectory
{
    public interface IMeetingService
    {
        Task<List<Meeting>> GetAllMeetingsAsync();
        Task<Meeting?> GetMeetingByIdAsync(int id);
        Task<Meeting> CreateMeetingAsync(MeetingCreateDto meetingDto);
        Task<Meeting?> UpdateMeetingAsync(int id, MeetingCreateDto meetingDto); 
        Task<bool> DeleteMeetingAsync(int id);
    }
}