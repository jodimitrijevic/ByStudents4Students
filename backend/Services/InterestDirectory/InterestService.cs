using backend.DTOs.InterestDirectory;

public class InterestService : IInterestService
{
    private readonly IInterestRepository _repository;

    public InterestService(IInterestRepository repository)
    {
        _repository = repository;
    }       

    public async Task<List<InterestDTO>> GetAllAsync()
    {
        var interests = await _repository.GetAllAsync();

        return interests.Select(i => new InterestDTO
        {
            Id = i.Id,
            Name = i.Name,
            InterestCategoryId = i.InterestCategoryId,
            InterestCategoryName = i.InterestCategory.Name
        }).ToList();
    }

    public async Task<InterestDTO?> GetByIdAsync(int id)
    {
        var interest = await _repository.GetByIdAsync(id);

        if (interest == null)
            return null;

        return new InterestDTO
        {
            Id = interest.Id,
            Name = interest.Name,
            InterestCategoryId = interest.InterestCategoryId,
            InterestCategoryName = interest.InterestCategory.Name
        };
    }
}