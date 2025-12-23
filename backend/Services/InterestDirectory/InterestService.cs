using AutoMapper;
using backend.DTOs.InterestDirectory;

public class InterestService : IInterestService
{
    private readonly IInterestRepository _repository;
    private readonly IMapper _mapper;

    public InterestService(IInterestRepository repository, IMapper mapper)
    {
        _repository = repository;
        _mapper = mapper;
    }       

    public async Task<List<InterestDTO>> GetAllAsync()
    {
        var interests = await _repository.GetAllAsync();
        return _mapper.Map<List<InterestDTO>>(interests);
    }

    public async Task<InterestDTO?> GetByIdAsync(int id)
    {
        var interest = await _repository.GetByIdAsync(id);

        if (interest == null)
            return null;

        return _mapper.Map<InterestDTO>(interest);
    }

    public async Task<List<InterestDTO>> GetByCategoryAsync(int categoryId)
    {
        var interests = await _repository.GetByCategoryAsync(categoryId);
        return _mapper.Map<List<InterestDTO>>(interests);
    }
}