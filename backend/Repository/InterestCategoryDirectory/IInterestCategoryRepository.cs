using backend.Models;

namespace backend.Repository.InterestCategoryDirectory
{
    public interface IInterestCategoryRepository
    {
        Task<List<InterestCategory>> GetAllAsync();
        Task<InterestCategory?> GetByIdAsync(int id);
    }
}