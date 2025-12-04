using backend.Models;
using backend.DTOs.UniversityDirectory;

namespace backend.Services.UniversityDirectory
{
    public interface IUniversityService
    {
        Task<List<UniversityDto>> GetAllUniversityAsync();
        Task<UniversityDto?> GetUniversityByIdAsync(int id);
    }
}