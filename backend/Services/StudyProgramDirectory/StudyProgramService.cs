using AutoMapper;
using backend.DTOs.StudyProgramDirectory;
using backend.Models;
using backend.Repository.StudyProgramDirectory;

namespace backend.Services.StudyProgramDirectory
{
    public class StudyProgramService : IStudyProgramService
    {
        private readonly IStudyProgramRepository _repository;
        private readonly IMapper _mapper;

        public StudyProgramService(IStudyProgramRepository repository, IMapper mapper)
        {
            _repository = repository;
            _mapper = mapper;
        }

        public async Task<List<StudyProgramDTO>> GetAllAsync()
        {
            var programs = await _repository.GetAllAsync();
            return _mapper.Map<List<StudyProgramDTO>>(programs);
        }

        public async Task<StudyProgramDTO?> GetByIdAsync(int id)
        {
            var program = await _repository.GetByIdAsync(id);
            if (program == null)
                return null;
            return _mapper.Map<StudyProgramDTO>(program);
        }

        public async Task<List<StudyProgramDTO>> GetByFacultyIdAsync(int facultyId)
        {
            var programs = await _repository.GetByFacultyIdAsync(facultyId);
            return _mapper.Map<List<StudyProgramDTO>>(programs);
        }

        public async Task<List<StudyProgramDTO>> GetByFacultyAndLevelAsync(int facultyId, string studyLevel)
        {

            var programs = await _repository.GetByFacultyAndLevelAsync(facultyId, studyLevel);
            return _mapper.Map<List<StudyProgramDTO>>(programs);
        }

        public async Task<List<string>> GetStudyLevelsByFacultyAsync(int facultyId)
        {
            return await _repository.GetStudyLevelsByFacultyAsync(facultyId);
        }

        public async Task<int> GetProgramDurationAsync(int programId)
        {
            var duration = await _repository.GetProgramDurationAsync(programId);
            return duration;
        }

        public async Task<List<StudyProgram>> GetProgramsByLevelAsync(string studyLevel)
        {
            return await _repository.GetStudyProgramsByLevelAsync(studyLevel);
        }
    }
}
