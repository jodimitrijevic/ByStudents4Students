using backend.Models;
using backend.DTOs.FacultyDirectory;

namespace backend.Services.FacultyDirectory
{
    public interface IFacultyService
    {
        Task<List<FacultyDTO>> GetAllFacultyAsync();
	    Task<FacultyDTO?> GetFacultyByIdAsync(int id);
        Task<List<FacultyDTO>> GetFacultiesByUniversityIdAsync(int universityId);
    }
}