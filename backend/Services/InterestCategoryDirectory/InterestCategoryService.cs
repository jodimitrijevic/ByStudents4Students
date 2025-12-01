using backend.Models;
using backend.Repository.InterestCategoryDirectory;

public class InterestCategoryService : IInterestCategoryService
{
    private readonly IInterestCategoryRepository _repository;

    public InterestCategoryService(IInterestCategoryRepository repository)
    {
        _repository = repository;
    }

    public async Task<List<InterestCategory>> GetAllAsync()
    {
        return await _repository.GetAllAsync();
    }

    public async Task<InterestCategory?> GetByIdAsync(int id)
    {
        return await _repository.GetByIdAsync(id);
    }
}