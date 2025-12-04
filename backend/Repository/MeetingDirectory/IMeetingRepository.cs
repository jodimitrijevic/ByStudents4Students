using backend.Models;

namespace backend.Repository.MeetingDirectory
{
    public interface IMeetingRepository
    {
        Task<List<Meeting>> GetAllAsync();
        Task<Meeting?> GetByIdAsync(int id);
        Task<Meeting> CreateAsync(Meeting meeting);
        Task<Meeting?> UpdateAsync(Meeting meeting); // Dodali smo Update
        Task<bool> DeleteAsync(int id);
    }
}