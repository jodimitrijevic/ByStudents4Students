using AutoMapper;
using backend.DTOs.SubjectDirectory;
using backend.Models;
using backend.Repository.SubjectDirectory;

namespace backend.Services.SubjectDirectory
{
    public class SubjectService : ISubjectService
    {
        private readonly ISubjectRepository _repository;
        private readonly IMapper _mapper;

        public SubjectService(ISubjectRepository repository, IMapper mapper)
        {
            _repository = repository;
            _mapper = mapper;
        }

        public async Task<List<SubjectDTO>> GetAllSubjectsAsync()
        {
            var subjects = await _repository.GetAllAsync();
            return _mapper.Map<List<SubjectDTO>>(subjects);
        }
           

        public async Task<SubjectDTO?> GetSubjectByIdAsync(int id)
        {
            var subject = await _repository.GetByIdAsync(id);
            if (subject == null) return null;
            return _mapper.Map<SubjectDTO>(subject);
        }

        public async Task<List<SubjectDTO>> GetByStudyProgramIdAsync(int studyProgramId)
        {
            var subjects = await _repository.GetByStudyProgramIdAsync(studyProgramId);
            return _mapper.Map<List<SubjectDTO>>(subjects);
        }

        public async Task<List<int>> GetYearsByProgramAsync(int programId)
        {
            return await _repository.GetYearsByProgramAsync(programId);
        }

        public async Task<List<SubjectDTO>> GetSubjectsByProgramAndYearAsync(int programId, int year)
        {
            var subjects = await _repository.GetSubjectsByProgramAndYearAsync(programId, year);
            return _mapper.Map<List<SubjectDTO>>(subjects);
        }


    }
}
