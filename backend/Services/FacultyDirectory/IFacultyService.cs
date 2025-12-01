using backend.Models;

namespace backend.Services.FacultyDirectory
{
    public interface IFacultyService
    {
        Task<List<Faculty>> GetAllFacultyAsync();
	    Task<Faculty?> GetFacultyByIdAsync(int id);
    }
}