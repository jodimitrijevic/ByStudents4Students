using backend.Models;
using backend.DTOs;

namespace backend.Services.MeetingDirectory
{
    public interface IMeetingService
    {
        Task<List<Meeting>> GetAllMeetingsAsync();
        Task<Meeting?> GetMeetingByIdAsync(int id);
        Task<Meeting> CreateMeetingAsync(MeetingCreateUpdateDto meetingDto);
        Task<Meeting?> UpdateMeetingAsync(int id, MeetingCreateUpdateDto meetingDto); // Dodali smo Update
        Task<bool> DeleteMeetingAsync(int id);
    }
}