using backend.Models;

namespace backend.Repository.CityDirectory
{
    public interface ICityRepository
    {
        Task<List<City>> GetAllAsync();
        Task<City?> GetByIdAsync(int id); 
    }
}