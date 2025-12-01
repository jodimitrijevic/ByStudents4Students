using backend.Models;

public interface IInterestService
{
    Task<List<Interest>> GetAllAsync();
    Task<Interest?> GetByIdAsync(int id);
}