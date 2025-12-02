using AutoMapper;
using backend.DTOs.SubjectDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class SubjectProfile : Profile
    {
        public SubjectProfile()
        {
            CreateMap<Subject, SubjectDTO>();
        }
    }
}
