using backend.Models;

namespace backend.Repository.UniveristyDirectory
{
    public interface IUniversityRepository
    {
        Task<List<University>> GetAllAsync();
        Task<University?> GetByIdAsync(int id);
    }
}