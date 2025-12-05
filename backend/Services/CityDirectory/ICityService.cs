using backend.Models;
using backend.DTOs.CityDirectory;

namespace backend.Services.CityDirectory
{
    public interface ICityService
    {
        Task<List<CityDto>> GetAllCityAsync();
        Task<CityDto?> GetCityByIdAsync(int id);
    }
}