using backend.Models;
public interface IInterestCategoryService
{
    Task<List<InterestCategory>> GetAllAsync();
    Task<InterestCategory?> GetByIdAsync(int id);
}