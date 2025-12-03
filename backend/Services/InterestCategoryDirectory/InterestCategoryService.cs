using AutoMapper;
using backend.DTOs.InterestCategoryDirectory;
using backend.Models;
using backend.Repository.InterestCategoryDirectory;

public class InterestCategoryService : IInterestCategoryService
{
    private readonly IInterestCategoryRepository _repository;
    private readonly IMapper _mapper;

    public InterestCategoryService(IInterestCategoryRepository repository, IMapper mapper)
    {
        _repository = repository;
        _mapper = mapper;
    }

    public async Task<List<InterestCategoryDTO>> GetAllAsync()
    {
        var categories = await _repository.GetAllAsync();

        return _mapper.Map<List<InterestCategoryDTO>>(categories);
    }

    public async Task<InterestCategoryDTO?> GetByIdAsync(int id)
    {
        var category = await _repository.GetByIdAsync(id);
        if (category == null) return null;

        return _mapper.Map<InterestCategoryDTO>(category);
    }
}