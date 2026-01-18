namespace backend.DTOs.UserDirectory
{
    public class RecommendedUserDto
    {
        public int UserId { get; set; }

        public string FirstName { get; set; } = null!;
        public string LastName { get; set; } = null!;
        public string? ProfileImage { get; set; }

        public string FacultyName { get; set; } = null!;
        public string StudyProgramName { get; set; } = null!;
        public string CityName { get; set; } = null!;

        public double MatchScore { get; set; }
        public string? Status { get; set; }

        public int CityId { get; set; }
        public int UniversityId { get; set; }
        public int FacultyId { get; set; }
        public int StudyProgramId { get; set; }
        public string? Gender { get; set; }
        public int StudyYear { get; set; }
        public string? StudyLevel { get; set; }
        public double? Latitude { get; set; }
        public double? Longitude { get; set; }

        public List<UserInterestDto> Interests { get; set; } = new();
    }
}
