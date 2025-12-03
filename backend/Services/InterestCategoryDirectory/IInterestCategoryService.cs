using backend.DTOs.InterestCategoryDirectory;
using backend.DTOs.InterestDirectory;

public interface IInterestCategoryService
{
    Task<List<InterestCategoryDTO>> GetAllAsync();
    Task<InterestCategoryDTO?> GetByIdAsync(int id);
}