using backend.Models;

namespace backend.Repository.FacultyDirectory
{
    public interface IFacultyRepository
    {
        Task<List<Faculty>> GetAllAsync();
        Task<Faculty?> GetByIdAsync(int id);
    }
}