namespace backend.DTOs.UserDirectory
{
    public class RecommendedUserFilterDto
    {
        public int? CityId { get; set; }
        public int? UniversityId { get; set; }
        public int? FacultyId { get; set; }
        public int? StudyProgramId { get; set; }

        public string? Gender { get; set; }

        public string? StudyLevel { get; set; }
        public int? StudyYear { get; set; }

        public List<int>? ActivityTypeInterestIds { get; set; }

        public int? SubjectId { get; set; }
        public string? Status { get; set; }
    }
}
