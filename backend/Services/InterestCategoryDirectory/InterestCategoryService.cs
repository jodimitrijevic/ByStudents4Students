using backend.DTOs.InterestCategoryDirectory;
using backend.Models;
using backend.Repository.InterestCategoryDirectory;

public class InterestCategoryService : IInterestCategoryService
{
    private readonly IInterestCategoryRepository _repository;

    public InterestCategoryService(IInterestCategoryRepository repository)
    {
        _repository = repository;
    }

    public async Task<List<InterestCategoryDTO>> GetAllAsync()
    {
        var categories = await _repository.GetAllAsync();

        return categories.Select(c => new InterestCategoryDTO
        {
            Id = c.Id,
            Name = c.Name
        }).ToList();
    }

    public async Task<InterestCategoryDTO?> GetByIdAsync(int id)
    {
        var category = await _repository.GetByIdAsync(id);
        if (category == null) return null;

        return new InterestCategoryDTO
        {
            Id = category.Id,
            Name = category.Name
        };
    }
}