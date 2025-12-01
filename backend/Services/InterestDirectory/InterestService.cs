using backend.Models;

public class InterestService : IInterestService
{
    private readonly IInterestRepository _repository;

    public InterestService(IInterestRepository repository)
    {
        _repository = repository;
    }       

    public async Task<List<Interest>> GetAllAsync()
    {
        return await _repository.GetAllAsync();
    }

    public async Task<Interest?> GetByIdAsync(int id)
    {
        return await _repository.GetByIdAsync(id);
    }
}