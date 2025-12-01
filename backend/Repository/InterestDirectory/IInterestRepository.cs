using backend.Models;

public interface IInterestRepository
{
    Task<List<Interest>> GetAllAsync();
    Task<Interest?> GetByIdAsync(int id);
}