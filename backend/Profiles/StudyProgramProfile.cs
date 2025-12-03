using AutoMapper;
using backend.DTOs.StudyProgramDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class StudyProgramProfile : Profile
    {
        public StudyProgramProfile ()
        {
            CreateMap<StudyProgram, StudyProgramDTO>();
        }
    }
}
