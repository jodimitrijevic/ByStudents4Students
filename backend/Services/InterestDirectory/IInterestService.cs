using backend.DTOs.InterestDirectory;

public interface IInterestService
{
    Task<List<InterestDTO>> GetAllAsync();
    Task<InterestDTO?> GetByIdAsync(int id);
    Task<List<InterestDTO>> GetByCategoryAsync(int categoryId);
}